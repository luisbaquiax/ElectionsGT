package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import jakarta.validation.constraints.Pattern;

public record FiltroEstadoRequest(
        @Pattern(
                regexp = "PENDIENTE|OBSERVADO|RECHAZADO|APROBADO",
                message = "Use PENDIENTE, OBSERVADO, RECHAZADO o APROBADO.")
        String estado) {

    public EstadoSolicitud aEstado() {
        return estado == null ? null : EstadoSolicitud.valueOf(estado);
    }
}
