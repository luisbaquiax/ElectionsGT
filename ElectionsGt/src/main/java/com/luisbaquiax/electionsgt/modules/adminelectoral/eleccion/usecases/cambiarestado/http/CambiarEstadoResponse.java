package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.usecases.cambiarestado.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;

import java.time.OffsetDateTime;

/** Fechas en hora de Guatemala. */
record CambiarEstadoResponse(
        String codigo,
        String nombre,
        EstadoEleccion estado,
        Calendario calendario,
        long version) {

    record Calendario(
            OffsetDateTime limitePartidos,
            OffsetDateTime limiteCandidaturas,
            OffsetDateTime limiteEmpadronamiento,
            OffsetDateTime inicioJornada,
            OffsetDateTime cierreJornada) {
    }
}
