package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import jakarta.validation.constraints.Pattern;

record FiltroPadronRequest(
        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio,

        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String centro,

        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String mesa) {

    FiltroUbicacion aFiltro() {
        return new FiltroUbicacion(departamento, municipio, centro, mesa);
    }
}
