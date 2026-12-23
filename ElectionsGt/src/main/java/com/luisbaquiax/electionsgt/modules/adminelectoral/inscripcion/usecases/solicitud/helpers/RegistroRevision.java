package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.solicitud.helpers;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IRevisionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Revision;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Guarda el historial y avisa de los envíos y las resoluciones.
 * Requiere una transacción abierta.
 */
@Component
@RequiredArgsConstructor
public class RegistroRevision {

    private final IRevisionRepository revisiones;
    private final ApplicationEventPublisher eventos;

    /** @return la entrada que se agregó al historial */
    public Revision registrarEnvio(PartidoEnviado envio, long usuarioId) {
        Revision revision = agregarEnvio(
                TipoTramite.PARTIDO,
                envio.partidoId(),
                envio.anterior(),
                usuarioId,
                envio.enviadoEn());
        eventos.publishEvent(envio);
        return revision;
    }

    /** @return la entrada que se agregó al historial */
    public Revision registrarEnvio(CandidaturaEnviada envio, long usuarioId) {
        Revision revision = agregarEnvio(
                TipoTramite.CANDIDATURA,
                envio.candidaturaId(),
                envio.anterior(),
                usuarioId,
                envio.enviadaEn());
        eventos.publishEvent(envio);
        return revision;
    }

    /** Solicitud nueva o reenviada por su representante. */
    private Revision agregarEnvio(
            TipoTramite tramite,
            long solicitudId,
            EstadoSolicitud anterior,
            long usuarioId,
            Instant ahora) {
        Revision revision = new Revision(
                anterior,
                EstadoSolicitud.PENDIENTE,
                null,
                usuarioId,
                ahora);
        revisiones.agregar(tramite, solicitudId, revision);
        return revision;
    }

    public void registrarResolucion(SolicitudRevisada resolucion, long usuarioId) {
        revisiones.agregar(resolucion.tramite(), resolucion.solicitudId(), new Revision(
                EstadoSolicitud.PENDIENTE,
                resolucion.estado(),
                resolucion.motivo(),
                usuarioId,
                resolucion.revisadaEn()));
        eventos.publishEvent(resolucion);
    }
}
