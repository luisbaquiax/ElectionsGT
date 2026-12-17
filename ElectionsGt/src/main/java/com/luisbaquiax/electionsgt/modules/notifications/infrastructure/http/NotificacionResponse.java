package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;

/** No incluye el contenido del mensaje. */
record NotificacionResponse(
        long id,
        String destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        EstadoEnvio estado,
        int intentos,
        String ultimoError,
        OffsetDateTime creadaEn,
        OffsetDateTime enviadaEn) {

    static NotificacionResponse desde(Notificacion notificacion) {
        return new NotificacionResponse(
                notificacion.id(),
                notificacion.destinatario(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                notificacion.estado(),
                notificacion.intentos(),
                notificacion.ultimoError(),
                HoraGuatemala.desde(notificacion.creadaEn()),
                notificacion.enviadaEn() == null
                        ? null
                        : HoraGuatemala.desde(notificacion.enviadaEn()));
    }
}
