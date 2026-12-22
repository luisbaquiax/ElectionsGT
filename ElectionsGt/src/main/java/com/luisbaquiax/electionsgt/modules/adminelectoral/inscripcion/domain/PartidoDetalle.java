package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain;

import java.util.List;

public record PartidoDetalle(Partido partido, String eleccion, List<Revision> historial) {
}
