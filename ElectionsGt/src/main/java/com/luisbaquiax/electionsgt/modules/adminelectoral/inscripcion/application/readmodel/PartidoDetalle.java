package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.readmodel;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.util.List;

public record PartidoDetalle(Partido partido, String eleccion, List<Revision> historial) {
}
