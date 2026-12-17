package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.solicitud.RevisionResponse;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;
import java.util.List;

/** Solo para el representante, los revisores y el administrador. */
record CandidaturaResponse(
        long id,
        String eleccion,
        PartidoPostulanteResponse partido,
        String cui,
        String nombre,
        Cargo cargo,
        String municipio,
        EstadoSolicitud estado,
        String fotografia,
        String documento,
        OffsetDateTime creadaEn,
        OffsetDateTime actualizadaEn,
        long version,
        List<RevisionResponse> historial) {

    static CandidaturaResponse desde(CandidaturaDetalle detalle) {
        Candidatura candidatura = detalle.candidatura();
        String ruta = "/api/candidaturas/" + candidatura.id();
        return new CandidaturaResponse(
                candidatura.id(),
                detalle.eleccion(),
                PartidoPostulanteResponse.desde(detalle.partido()),
                candidatura.ciudadano().valor(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.estado(),
                ruta + "/fotografia",
                ruta + "/documento",
                HoraGuatemala.desde(candidatura.creadaEn()),
                HoraGuatemala.desde(candidatura.actualizadaEn()),
                candidatura.version(),
                RevisionResponse.desde(detalle.historial()));
    }
}
