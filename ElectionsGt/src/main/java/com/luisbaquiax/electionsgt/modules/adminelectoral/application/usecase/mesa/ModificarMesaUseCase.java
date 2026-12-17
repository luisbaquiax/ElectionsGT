package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Mesa;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ModificarMesaUseCase {

    private final UbicacionMesas ubicacion;
    private final IMesaRepository mesas;

    @Transactional
    public Mesa ejecutar(String eleccion, String codigoCentro, String codigo, int capacidad) {
        Centro centro = ubicacion.bloquearParaCambios(eleccion, codigoCentro);
        Mesa mesa = mesas.buscar(centro.id(), codigo).orElseThrow(NoEncontrado::mesa);
        return mesas.guardar(mesa.conCapacidad(capacidad));
    }
}
