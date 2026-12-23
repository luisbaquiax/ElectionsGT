package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public record ListarCentrosQuery(String eleccion, SolicitudPagina pagina) {
}
