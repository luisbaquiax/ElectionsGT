package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Parte transaccional del empadronamiento, con el ciudadano ya verificado en RENAP. */
@Component
@RequiredArgsConstructor
public class EmpadronarTransaccion {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;
    private final EmpadronarValidator validator;
    private final AsignadorMesa asignador;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    /**
     * Si algo falla, la transacción libera también el lugar ocupado.
     *
     * @param verificadoEn cuándo respondió RENAP
     */
    @Transactional
    public EmpadronarResult registrar(
            EmpadronarCommand command,
            CiudadanoResumen ciudadano,
            Instant verificadoEn) {
        Eleccion eleccion = elecciones.bloquearCompartida(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command.ciudadano());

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
        return EmpadronarResult.desde(detalle);
    }
}
