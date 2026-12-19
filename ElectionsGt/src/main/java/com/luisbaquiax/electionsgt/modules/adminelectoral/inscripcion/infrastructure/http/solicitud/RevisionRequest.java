package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RevisionCommand;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RevisionRequest(
        @NotNull(message = "El estado es obligatorio.")
        EstadoSolicitud estado,

        @Size(max = 500, message = "El motivo no puede superar 500 caracteres.")
        String motivo,

        @NotNull(message = "La versión consultada es obligatoria.")
        Long version) {

    public RevisionCommand aComando() {
        return new RevisionCommand(estado, motivo, version);
    }
}
