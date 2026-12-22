package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.eliminar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.ProteccionMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EliminarCentroUseCase {

    private final ProteccionMunicipio proteccionMunicipio;
    private final IEleccionRepository elecciones;
    private final ICentroRepository centros;

    @Transactional
    public void ejecutar(String codigoEleccion, String codigoCentro) {
        Eleccion eleccion = elecciones.bloquear(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        eleccion.exigirConfiguracion();

        Centro centro = centros.buscar(eleccion.id(), codigoCentro)
                .orElseThrow(NoEncontrado::centro);
        proteccionMunicipio.exigirQuePuedaRetirarse(centro);
        centros.eliminar(centro.id());
    }
}
