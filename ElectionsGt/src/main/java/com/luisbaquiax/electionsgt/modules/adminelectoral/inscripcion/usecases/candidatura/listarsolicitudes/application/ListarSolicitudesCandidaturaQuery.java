package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** Un estado, cargo o municipio nulo no filtra. */
public record ListarSolicitudesCandidaturaQuery(
        EstadoSolicitud estado,
        Cargo cargo,
        String municipio,
        Solicitante solicitante,
        SolicitudPagina pagina) {
}
