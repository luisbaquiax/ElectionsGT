package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events;

import java.time.Instant;

/**
 * Se publica dentro de la transacción que cierra la elección. Quien la atienda debe hacerlo
 * de forma síncrona: si falla, la elección no se cierra.
 */
public record EleccionCerrada(long eleccionId, String codigo, Instant cerradaEn) {
}
