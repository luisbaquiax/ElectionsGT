package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.centro;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.CentroConOcupacion;

record CentroResponse(
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        long mesas,
        long capacidad,
        long ocupados) {

    static CentroResponse desde(CentroConOcupacion datos) {
        Centro centro = datos.centro();
        return new CentroResponse(
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                centro.departamento(),
                centro.municipio(),
                datos.mesas(),
                datos.capacidad(),
                datos.ocupados());
    }
}
