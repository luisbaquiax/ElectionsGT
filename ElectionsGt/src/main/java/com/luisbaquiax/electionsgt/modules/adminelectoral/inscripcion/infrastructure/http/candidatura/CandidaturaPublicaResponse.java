package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.CandidaturaDetalle;

/** Lo que ve cualquier persona: sin CUI ni documentos. */
record CandidaturaPublicaResponse(
        long id,
        String nombre,
        Cargo cargo,
        String municipio,
        PartidoPostulanteResponse partido,
        String fotografia) {

    static CandidaturaPublicaResponse desde(CandidaturaDetalle detalle) {
        Candidatura candidatura = detalle.candidatura();
        return new CandidaturaPublicaResponse(
                candidatura.id(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                PartidoPostulanteResponse.desde(detalle.partido()),
                "/api/archivos/" + candidatura.fotografiaId());
    }
}
