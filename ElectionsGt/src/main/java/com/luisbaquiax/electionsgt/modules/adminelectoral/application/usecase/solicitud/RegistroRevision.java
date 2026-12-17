package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IRevisionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Revision;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.time.Instant;

/** Guarda el historial y avisa de las resoluciones. Requiere una transacción abierta. */
@Component
@RequiredArgsConstructor
public class RegistroRevision {

    private final IRevisionRepository revisiones;
    private final ApplicationEventPublisher eventos;

    /** Solicitud nueva o reenviada por su representante. No genera aviso. */
    public void registrarEnvio(
            TipoTramite tramite,
            long solicitudId,
            EstadoSolicitud anterior,
            long usuarioId,
            Instant ahora) {

        revisiones.agregar(tramite, solicitudId, new Revision(
                anterior,
                EstadoSolicitud.PENDIENTE,
                null,
                usuarioId,
                ahora));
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
