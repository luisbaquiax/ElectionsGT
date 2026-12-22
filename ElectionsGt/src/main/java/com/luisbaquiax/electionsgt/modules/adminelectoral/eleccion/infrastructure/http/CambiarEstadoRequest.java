package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import jakarta.validation.constraints.NotNull;

record CambiarEstadoRequest(
        @NotNull(message = "El estado es obligatorio.")
        EstadoEleccion estado) {
}
