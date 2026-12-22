package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.PartidoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.RevisionResponse;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;
import java.util.List;

/** Solo para el representante, los revisores y el administrador. */
record PartidoResponse(
        long id,
        String eleccion,
        String nombre,
        String siglas,
        String telefono,
        String representante,
        EstadoSolicitud estado,
        String logotipo,
        String documento,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn,
        long version,
        List<RevisionResponse> historial) {

    static PartidoResponse desde(PartidoDetalle detalle) {
        Partido partido = detalle.partido();
        String ruta = "/api/partidos/" + partido.id();
        return new PartidoResponse(
                partido.id(),
                detalle.eleccion(),
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante().valor(),
                partido.estado(),
                ruta + "/logotipo",
                ruta + "/documento",
                HoraGuatemala.desde(partido.creadoEn()),
                HoraGuatemala.desde(partido.actualizadoEn()),
                partido.version(),
                RevisionResponse.desde(detalle.historial()));
    }
}
