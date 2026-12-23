package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarresultados.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;

/** Los valores nulos del filtro no filtran. */
public record ConsultarResultadosQuery(
        String eleccion,
        FiltroResultados filtro,
        SolicitudPagina pagina) {
}
