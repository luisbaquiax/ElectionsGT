package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.eleccion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record ModificarEleccionRequest(
        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
        String nombre,

        @Valid
        @NotNull(message = "El calendario es obligatorio.")
        CalendarioRequest calendario,

        @NotNull(message = "La versión consultada es obligatoria.")
        Long version) {
}
