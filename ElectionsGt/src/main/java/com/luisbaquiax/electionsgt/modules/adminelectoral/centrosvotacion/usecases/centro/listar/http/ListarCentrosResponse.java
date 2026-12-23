package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.listar.http;

record ListarCentrosResponse(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {
}
