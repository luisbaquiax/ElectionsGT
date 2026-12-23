package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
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

/** Parte transaccional de la inscripción, con los archivos ya subidos. */
@Component
@RequiredArgsConstructor
public class InscribirCandidaturaTransaccion {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final InscribirCandidaturaValidator validator;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final Clock reloj;

    /** El bloqueo compartido impide que la elección cambie de estado mientras se inscribe. */
    @Transactional
    public InscribirCandidaturaResult registrar(
            InscribirCandidaturaCommand command,
            CiudadanoResumen candidato,
            long fotografiaId,
            long documentoId) {
        Eleccion eleccion = elecciones.bloquearCompartida(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        Partido partido = validator.validar(eleccion, command);
        Instant ahora = reloj.instant();
        Candidatura candidatura = candidaturas.guardar(new Candidatura(
                null,
                partido.eleccionId(),
                partido.id(),
                command.ciudadano(),
                candidato.nombres() + " " + candidato.apellidos(),
                command.cargo(),
                command.municipio(),
                fotografiaId,
                documentoId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora));
        registro.registrarEnvio(
                new CandidaturaEnviada(
                        candidatura.id(),
                        candidatura.nombre(),
                        candidatura.cargo(),
                        candidatura.municipio(),
                        partido.representante(),
                        null,
                        ahora),
                command.solicitante().usuarioId());
        return InscribirCandidaturaResult.desde(detalle.de(candidatura));
    }
}
