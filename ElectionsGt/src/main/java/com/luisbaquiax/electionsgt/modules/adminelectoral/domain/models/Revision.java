package com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;

import java.time.Instant;

/** Entrada del historial. El estado anterior es nulo en una solicitud nueva. */
public record Revision(
        EstadoSolicitud anterior,
        EstadoSolicitud nuevo,
        String motivo,
        long usuarioId,
        Instant fecha) {
}
