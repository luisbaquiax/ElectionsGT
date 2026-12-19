package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Revision;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;
import java.util.List;

/** Entrada del historial. {@code usuarioId} es el id de la cuenta que actuó. */
public record RevisionResponse(
        EstadoSolicitud anterior,
        EstadoSolicitud nuevo,
        String motivo,
        long usuarioId,
        OffsetDateTime fecha) {

    public static List<RevisionResponse> desde(List<Revision> historial) {
        return historial.stream()
                .map(revision -> new RevisionResponse(
                        revision.anterior(),
                        revision.nuevo(),
                        revision.motivo(),
                        revision.usuarioId(),
                        HoraGuatemala.desde(revision.fecha())))
                .toList();
    }
}
