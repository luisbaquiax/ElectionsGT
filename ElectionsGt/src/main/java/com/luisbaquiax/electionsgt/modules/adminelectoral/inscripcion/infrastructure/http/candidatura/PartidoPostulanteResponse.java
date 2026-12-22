package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;

record PartidoPostulanteResponse(long id, String nombre, String siglas) {

    static PartidoPostulanteResponse desde(Partido partido) {
        return new PartidoPostulanteResponse(
                partido.id(),
                partido.nombre(),
                partido.siglas());
    }
}
