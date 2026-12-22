package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.ocupacion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.NivelOcupacion;
import jakarta.validation.constraints.Pattern;

/** Sin nivel, agrupa por departamento. */
record FiltroOcupacionRequest(
        @Pattern(
                regexp = "DEPARTAMENTO|MUNICIPIO|CENTRO|MESA",
                message = "Use DEPARTAMENTO, MUNICIPIO, CENTRO o MESA.")
        String nivel,

        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio,

        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String centro) {

    NivelOcupacion aNivel() {
        return nivel == null ? NivelOcupacion.DEPARTAMENTO : NivelOcupacion.valueOf(nivel);
    }

    FiltroUbicacion aFiltro() {
        return new FiltroUbicacion(departamento, municipio, centro, null);
    }
}
