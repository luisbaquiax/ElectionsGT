package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.partido.listaraprobados.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarPartidosAprobadosQuery(String eleccion, SolicitudPagina pagina) {
}
