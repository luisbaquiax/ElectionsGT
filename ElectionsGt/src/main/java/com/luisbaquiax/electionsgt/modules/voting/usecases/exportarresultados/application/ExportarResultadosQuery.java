package com.luisbaquiax.electionsgt.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;

public record ExportarResultadosQuery(String eleccion, FiltroResultados filtro) {
}
