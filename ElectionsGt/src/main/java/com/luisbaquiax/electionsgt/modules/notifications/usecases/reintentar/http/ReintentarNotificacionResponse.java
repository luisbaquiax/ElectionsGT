package com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.http;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;

import java.time.OffsetDateTime;

/** No incluye el contenido del mensaje. Fechas en hora de Guatemala. */
record ReintentarNotificacionResponse(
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
}
