package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.exceptions.CandidacyNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.helpers.DetalleCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Parte transaccional de la corrección, con los archivos nuevos ya subidos. */
@Component
@RequiredArgsConstructor
public class CorregirCandidaturaTransaccion {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final CorregirCandidaturaValidator validator;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final Clock reloj;

    /** La candidatura corregida, para limpiar los archivos sustituidos, y el resultado. */
    record Correccion(Candidatura candidatura, CorregirCandidaturaResult result) {
    }

    /**
     * El bloqueo compartido impide que la elección cambie de estado mientras se corrige.
     *
     * @param fotografiaId nulo para conservar la actual
     * @param documentoId  nulo para conservar el actual
     */
    @Transactional
    public Correccion registrar(
            CorregirCandidaturaCommand command,
            Partido partido,
            CiudadanoResumen candidato,
            Long fotografiaId,
            Long documentoId) {
        Eleccion eleccion = elecciones.bloquearCompartidaPorId(partido.eleccionId())
                .orElseThrow(ElectionNotFoundException::new);
        Candidatura actual = candidaturas.buscar(command.candidaturaId())
                .orElseThrow(CandidacyNotFoundException::new);
        validator.validar(eleccion, partido, actual, command);
        Instant ahora = reloj.instant();
        Candidatura corregida = candidaturas.guardar(actual.corregir(
                command.ciudadano(),
                candidato.nombres() + " " + candidato.apellidos(),
                command.cargo(),
                command.municipio(),
                fotografiaId == null ? actual.fotografiaId() : fotografiaId,
                documentoId == null ? actual.documentoId() : documentoId,
                ahora));
        registro.registrarEnvio(
                new CandidaturaEnviada(
                        corregida.id(),
                        corregida.nombre(),
                        corregida.cargo(),
                        corregida.municipio(),
                        command.solicitante().cui(),
                        actual.estado(),
                        ahora),
                command.solicitante().usuarioId());
        return new Correccion(
                corregida,
                CorregirCandidaturaResult.desde(detalle.de(corregida)));
    }
}
