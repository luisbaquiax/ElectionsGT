package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;

/** Lo que ve cualquier persona: sin CUI, teléfono ni documentos. */
record PartidoPublicoResponse(long id, String nombre, String siglas, String logotipo) {

    static PartidoPublicoResponse desde(Partido partido) {
        return new PartidoPublicoResponse(
                partido.id(),
                partido.nombre(),
                partido.siglas(),
                "/api/archivos/" + partido.logotipoId());
    }
}
