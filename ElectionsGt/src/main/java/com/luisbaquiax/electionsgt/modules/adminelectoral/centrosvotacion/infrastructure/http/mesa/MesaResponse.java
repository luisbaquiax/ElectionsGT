package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Mesa;

record MesaResponse(String codigo, int capacidad, int ocupados, int disponibles) {

    static MesaResponse desde(Mesa mesa) {
        return new MesaResponse(
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados(),
                mesa.disponibles());
    }
}
