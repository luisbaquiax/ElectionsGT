package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.http;

/** Los datos más detallados que el nivel pedido son nulos. */
record ConsultarOcupacionResponse(
        String departamento,
        String municipio,
        String centro,
        String nombreCentro,
        String mesa,
        long capacidad,
        long ocupados,
        long disponibles) {
}
