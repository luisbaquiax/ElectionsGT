package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

/** Un valor nulo no filtra. */
public record FiltroPartidos(Long eleccionId, EstadoSolicitud estado, Cui representante) {
}
