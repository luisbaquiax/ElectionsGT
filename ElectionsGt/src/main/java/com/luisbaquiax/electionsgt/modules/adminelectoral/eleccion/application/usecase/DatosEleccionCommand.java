package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Calendario;

public record DatosEleccionCommand(String codigo, String nombre, Calendario calendario) {
}
