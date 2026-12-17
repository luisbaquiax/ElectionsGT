package com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

/** Un valor nulo no filtra. */
public record FiltroCandidaturas(
        Long eleccionId,
        EstadoSolicitud estado,
        Cui representante,
        Cargo cargo,
        String municipio) {
}
