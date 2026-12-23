package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** @param estado nulo para todos */
public record ListarSolicitudesPartidoQuery(
        EstadoSolicitud estado,
        Solicitante solicitante,
        SolicitudPagina pagina) {
}
