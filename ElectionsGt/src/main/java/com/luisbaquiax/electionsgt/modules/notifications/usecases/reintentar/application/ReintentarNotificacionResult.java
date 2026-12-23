package com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/** La notificación como estaba antes de volver a la cola, sin el contenido del mensaje. */
public record ReintentarNotificacionResult(
        long id,
        String destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        EstadoEnvio estado,
        int intentos,
        String ultimoError,
        Instant creadaEn,
        Instant enviadaEn) {

    static ReintentarNotificacionResult desde(Notificacion notificacion) {
        return new ReintentarNotificacionResult(
                notificacion.id(),
                notificacion.destinatario(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                notificacion.estado(),
                notificacion.intentos(),
                notificacion.ultimoError(),
                notificacion.creadaEn(),
                notificacion.enviadaEn());
    }
}
