package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Mesa;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarMesas {

    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;
    private final IMesaRepository mesas;

    @Transactional(readOnly = true)
    public Pagina<Mesa> listar(
            String codigoEleccion,
            String codigoCentro,
            SolicitudPagina solicitud) {

        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        Centro centro = centros.buscar(eleccion.id(), codigoCentro)
                .orElseThrow(NoEncontrado::centro);
        return mesas.listar(centro.id(), solicitud);
    }
}
