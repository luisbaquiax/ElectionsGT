package com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/** Una notificación y el estado de su envío. No incluye el contenido del mensaje. */
public record ListarNotificacionesResult(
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

    static ListarNotificacionesResult desde(Notificacion notificacion) {
        return new ListarNotificacionesResult(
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
