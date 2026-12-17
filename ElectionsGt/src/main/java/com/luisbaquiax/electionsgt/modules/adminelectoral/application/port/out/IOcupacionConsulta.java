package com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.NivelOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Ocupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

public interface IOcupacionConsulta {

    Pagina<Ocupacion> listar(
            long eleccionId,
            NivelOcupacion nivel,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud);
}
