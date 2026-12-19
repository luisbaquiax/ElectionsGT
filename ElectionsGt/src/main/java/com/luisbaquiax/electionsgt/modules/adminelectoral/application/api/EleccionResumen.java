package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;

import java.time.Instant;

public record EleccionResumen(
        long id,
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Instant limitePartidos,
        Instant limiteCandidaturas,
        Instant limiteEmpadronamiento,
        Instant inicioJornada,
        Instant cierreJornada) {
}
