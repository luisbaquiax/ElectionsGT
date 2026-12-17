package com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;

import java.util.List;

public record ResultadosPublicados(
        EleccionResumen eleccion,
        Publicacion publicacion,
        List<ResultadoAmbito> ambitos) {
}
