package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.revisar.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record RevisarCandidaturaRequest(
        @NotNull(message = "El estado es obligatorio.")
        EstadoSolicitud estado,

        @Size(max = 500, message = "El motivo no puede superar 500 caracteres.")
        String motivo,

        @NotNull(message = "La versión consultada es obligatoria.")
        Long version) {
}
