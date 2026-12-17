package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.eleccion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoEleccion;
import jakarta.validation.constraints.NotNull;

record CambiarEstadoRequest(
        @NotNull(message = "El estado es obligatorio.")
        EstadoEleccion estado) {
}
