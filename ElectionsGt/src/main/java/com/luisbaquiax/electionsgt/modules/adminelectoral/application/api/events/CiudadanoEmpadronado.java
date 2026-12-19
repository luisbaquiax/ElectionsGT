package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/**
 * Se publica dentro de la transacción que registra el empadronamiento.
 *
 * @param eleccion  nombre de la elección
 * @param ciudadano a quien se notifica
 * @param centro    nombre del centro
 * @param mesa      código de la mesa
 */
public record CiudadanoEmpadronado(
        long empadronamientoId,
        String eleccion,
        Cui ciudadano,
        String centro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    /** Omite los datos del ciudadano para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "CiudadanoEmpadronado[empadronamientoId=" + empadronamientoId + "]";
    }
}
