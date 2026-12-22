package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.mesa;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record ModificarMesaRequest(
        @NotNull(message = "La capacidad es obligatoria.")
        @Positive(message = "La capacidad debe ser mayor que cero.")
        Integer capacidad) {
}
