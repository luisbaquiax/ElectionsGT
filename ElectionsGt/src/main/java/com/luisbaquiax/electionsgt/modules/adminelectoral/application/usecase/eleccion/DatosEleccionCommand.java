package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.eleccion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Calendario;

public record DatosEleccionCommand(String codigo, String nombre, Calendario calendario) {
}
