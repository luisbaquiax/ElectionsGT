package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.NivelOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Ocupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public interface IOcupacionConsulta {

    Pagina<Ocupacion> listar(
            long eleccionId,
            NivelOcupacion nivel,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud);
}
