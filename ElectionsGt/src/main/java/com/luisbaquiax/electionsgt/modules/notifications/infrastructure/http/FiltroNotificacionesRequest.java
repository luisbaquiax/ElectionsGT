package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import jakarta.validation.constraints.Pattern;

record FiltroNotificacionesRequest(
        @Pattern(
                regexp = "PENDIENTE|ENVIADA|FALLIDA",
                message = "Use PENDIENTE, ENVIADA o FALLIDA.")
        String estado) {

    EstadoEnvio aEstado() {
        return estado == null ? null : EstadoEnvio.valueOf(estado);
    }
}
