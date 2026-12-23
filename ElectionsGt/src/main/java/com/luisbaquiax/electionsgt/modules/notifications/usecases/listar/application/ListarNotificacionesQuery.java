package com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** @param estado nulo para todas */
public record ListarNotificacionesQuery(EstadoEnvio estado, SolicitudPagina pagina) {
}
