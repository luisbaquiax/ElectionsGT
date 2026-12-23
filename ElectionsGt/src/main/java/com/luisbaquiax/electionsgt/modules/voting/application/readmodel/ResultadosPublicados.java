package com.luisbaquiax.electionsgt.modules.voting.application.readmodel;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;

import java.util.List;

/** Resultados con su publicación; los usan la consulta, la exportación y el PDF. */
public record ResultadosPublicados(
        EleccionResumen eleccion,
        Publicacion publicacion,
        List<ResultadoAmbito> ambitos) {
}
