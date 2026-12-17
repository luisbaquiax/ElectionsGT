package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.padron;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarPadron {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;

    @Transactional(readOnly = true)
    public EmpadronamientoDetalle propio(String codigoEleccion, Cui ciudadano) {
        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        return padron.buscar(eleccion.id(), ciudadano)
                .orElseThrow(NoEncontrado::empadronamiento);
    }

    @Transactional(readOnly = true)
    public Pagina<EmpadronamientoDetalle> listar(
            String codigoEleccion,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud) {

        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        return padron.listar(eleccion.id(), filtro, solicitud);
    }
}
