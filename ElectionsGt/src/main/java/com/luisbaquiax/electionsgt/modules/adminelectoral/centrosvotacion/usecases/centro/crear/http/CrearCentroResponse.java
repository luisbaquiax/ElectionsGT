package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.crear.http;

record CrearCentroResponse(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {
}
