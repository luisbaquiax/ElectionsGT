package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro;

public record DatosCentroCommand(
        String eleccion,
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio) {
}
