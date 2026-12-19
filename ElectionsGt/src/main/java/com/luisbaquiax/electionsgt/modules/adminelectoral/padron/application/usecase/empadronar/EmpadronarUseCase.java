package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.usecase.empadronar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.VerificadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EmpadronarUseCase {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;
    private final VerificadorCiudadano verificador;
    private final AsignadorMesa asignador;
    private final ApplicationEventPublisher eventos;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** Consulta RENAP antes de la transacción, que repite las reglas. */
    public EmpadronamientoDetalle ejecutar(String codigoEleccion, Cui ciudadano) {
        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        exigirPermitido(eleccion, ciudadano);
        CiudadanoResumen verificado = verificador.verificar(
                ciudadano,
                eleccion.calendario().inicioJornada());
        Instant verificadoEn = reloj.instant();

        return transaccion.execute(estado -> {
            Eleccion bloqueada = elecciones.bloquearCompartida(codigoEleccion)
                    .orElseThrow(NoEncontrado::eleccion);
            exigirPermitido(bloqueada, ciudadano);
            return registrar(bloqueada, verificado, verificadoEn);
        });
    }

    private void exigirPermitido(Eleccion eleccion, Cui ciudadano) {
        eleccion.exigirEmpadronamiento(reloj.instant());
        if (padron.existe(eleccion.id(), ciudadano))
            throw yaEmpadronado();
    }

    /** Si algo falla, la transacción libera también el lugar ocupado. */
    private EmpadronamientoDetalle registrar(
            Eleccion eleccion,
            CiudadanoResumen ciudadano,
            Instant verificadoEn) {

        long mesaId = asignador.asignar(
                eleccion.id(),
                ciudadano.cui(),
                ciudadano.codigoMunicipio());
        Empadronamiento registrado = padron.guardar(new Empadronamiento(
                null,
                eleccion.id(),
                ciudadano.cui(),
                mesaId,
                ciudadano.codigoMunicipio(),
                ciudadano.habilitado(),
                verificadoEn,
                reloj.instant()));
        EmpadronamientoDetalle detalle = padron.buscar(eleccion.id(), ciudadano.cui())
                .orElseThrow();
        eventos.publishEvent(new CiudadanoEmpadronado(
                registrado.id(),
                eleccion.nombre(),
                ciudadano.cui(),
                detalle.centro().nombre(),
                detalle.centro().direccion(),
                detalle.mesa(),
                registrado.registradoEn()));
        return detalle;
    }

    public static ConflictException yaEmpadronado() {
        return new ConflictException(
                "ya-empadronado",
                "Ya está empadronado en la elección.");
    }
}
