package com.luisbaquiax.electionsgt.modules.voting.usecases.verificarresultados.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public record VerificarResultadosQuery(String eleccion, SolicitudPagina pagina) {
}
