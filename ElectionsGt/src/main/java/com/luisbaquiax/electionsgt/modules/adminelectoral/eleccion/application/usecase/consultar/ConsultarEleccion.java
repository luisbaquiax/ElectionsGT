package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ConsultarEleccion {

    private final IEleccionRepository elecciones;

    public Eleccion obtener(String codigo) {
        return elecciones.buscar(codigo).orElseThrow(NoEncontrado::eleccion);
    }

    public Pagina<Eleccion> listar(SolicitudPagina solicitud) {
        return elecciones.listar(solicitud);
    }
}
