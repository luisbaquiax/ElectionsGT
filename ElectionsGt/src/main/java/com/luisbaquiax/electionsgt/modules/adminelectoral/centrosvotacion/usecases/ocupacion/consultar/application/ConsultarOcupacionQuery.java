package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.NivelOcupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

/** Los códigos nulos no filtran. */
public record ConsultarOcupacionQuery(
        String eleccion,
        NivelOcupacion nivel,
        String departamento,
        String municipio,
        String centro,
        SolicitudPagina pagina) {
}
