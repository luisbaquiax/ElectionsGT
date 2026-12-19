package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;

/** @param version la que consultó el revisor */
public record RevisionCommand(EstadoSolicitud estado, String motivo, long version) {

    public RevisionCommand {
        motivo = motivo == null || motivo.isBlank() ? null : motivo.strip();
    }
}
