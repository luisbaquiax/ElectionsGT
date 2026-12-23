package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarMesasQuery(String eleccion, String centro, SolicitudPagina pagina) {
}
