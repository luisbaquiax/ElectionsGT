package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;

public record CambiarEstadoCommand(String codigo, EstadoEleccion destino) {
}
