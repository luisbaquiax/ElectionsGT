package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** Un cargo o municipio nulo no filtra. */
public record ListarCandidaturasAprobadasQuery(
        String eleccion,
        Cargo cargo,
        String municipio,
        SolicitudPagina pagina) {
}
