package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.crear;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.UbicacionMesas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Mesa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CrearMesaUseCase {

    private final UbicacionMesas ubicacion;
    private final IMesaRepository mesas;

    @Transactional
    public Mesa ejecutar(String eleccion, String codigoCentro, String codigo, int capacidad) {
        Centro centro = ubicacion.bloquearParaCambios(eleccion, codigoCentro);
        return mesas.guardar(new Mesa(null, centro.id(), codigo, capacidad, 0));
    }
}
