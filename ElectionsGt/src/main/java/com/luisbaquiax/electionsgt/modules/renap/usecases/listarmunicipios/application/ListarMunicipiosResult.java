package com.luisbaquiax.electionsgt.modules.renap.usecases.listarmunicipios.application;

import com.luisbaquiax.electionsgt.modules.renap.application.api.MunicipioResumen;

public record ListarMunicipiosResult(
        String codigo,
        String nombre,
        String codigoDepartamento) {

    static ListarMunicipiosResult desde(MunicipioResumen municipio) {
        return new ListarMunicipiosResult(
                municipio.codigo(),
                municipio.nombre(),
                municipio.codigoDepartamento());
    }
}
