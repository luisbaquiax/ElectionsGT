package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.ocupacion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Ocupacion;

/** Los datos más detallados que el nivel pedido son nulos. */
record OcupacionResponse(
        String departamento,
        String municipio,
        String centro,
        String nombreCentro,
        String mesa,
        long capacidad,
        long ocupados,
        long disponibles) {

    static OcupacionResponse desde(Ocupacion ocupacion) {
        return new OcupacionResponse(
                ocupacion.departamento(),
                ocupacion.municipio(),
                ocupacion.centro(),
                ocupacion.nombreCentro(),
                ocupacion.mesa(),
                ocupacion.capacidad(),
                ocupacion.ocupados(),
                ocupacion.disponibles());
    }
}
