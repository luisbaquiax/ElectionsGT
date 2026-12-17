package com.luisbaquiax.electionsgt.modules.voting.application.port.out;

import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.ResultadosPublicados;

import java.util.Map;

public interface IResultadosPdf {

    /** @param territorios nombre por código; si falta uno, se muestra el código */
    byte[] generar(ResultadosPublicados resultados, Map<String, String> territorios);
}
