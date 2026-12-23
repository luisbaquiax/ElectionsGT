package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models;

import java.time.Instant;

public record Centro(
        Long id,
        long eleccionId,
        String codigo,
        String nombre,
        String direccion,
        String departamento,
        String municipio,
        Instant creadoEn) {

    public Centro {
        nombre = nombre.strip();
        direccion = direccion.strip();
    }

    public Centro modificar(
            String nuevoNombre,
            String nuevaDireccion,
            String nuevoDepartamento,
            String nuevoMunicipio) {

        return new Centro(
                id,
                eleccionId,
                codigo,
                nuevoNombre,
                nuevaDireccion,
                nuevoDepartamento,
                nuevoMunicipio,
                creadoEn);
    }
}
