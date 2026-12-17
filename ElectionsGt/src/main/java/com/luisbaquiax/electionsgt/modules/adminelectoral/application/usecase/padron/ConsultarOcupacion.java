package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.padron;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IOcupacionConsulta;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.NivelOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Ocupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarOcupacion {

    private final IEleccionRepository elecciones;
    private final IOcupacionConsulta ocupacion;

    @Transactional(readOnly = true)
    public Pagina<Ocupacion> listar(
            String codigoEleccion,
            NivelOcupacion nivel,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud) {

        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        return ocupacion.listar(eleccion.id(), nivel, filtro, solicitud);
    }
}
