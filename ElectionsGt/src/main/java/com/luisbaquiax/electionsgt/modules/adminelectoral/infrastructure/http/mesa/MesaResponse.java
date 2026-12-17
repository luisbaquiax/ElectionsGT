package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Mesa;

record MesaResponse(String codigo, int capacidad, int ocupados, int disponibles) {

    static MesaResponse desde(Mesa mesa) {
        return new MesaResponse(
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados(),
                mesa.disponibles());
    }
}
