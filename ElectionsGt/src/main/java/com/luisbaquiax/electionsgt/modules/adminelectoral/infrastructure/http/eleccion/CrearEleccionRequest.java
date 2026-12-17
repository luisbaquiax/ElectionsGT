package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.eleccion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record CrearEleccionRequest(
        @NotNull(message = "El código es obligatorio.")
        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
        String nombre,

        @Valid
        @NotNull(message = "El calendario es obligatorio.")
        CalendarioRequest calendario) {
}
