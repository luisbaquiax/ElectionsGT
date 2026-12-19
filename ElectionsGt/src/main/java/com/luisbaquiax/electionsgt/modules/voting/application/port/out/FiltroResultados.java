package com.luisbaquiax.electionsgt.modules.voting.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;

/** Los valores nulos no filtran. */
public record FiltroResultados(Cargo cargo, Nivel nivel, String departamento, String municipio) {

    public static FiltroResultados todos() {
        return new FiltroResultados(null, null, null, null);
    }
}
