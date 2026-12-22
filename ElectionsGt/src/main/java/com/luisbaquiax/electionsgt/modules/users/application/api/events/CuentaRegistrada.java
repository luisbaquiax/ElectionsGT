package com.luisbaquiax.electionsgt.modules.users.application.api.events;

import java.time.Instant;

/** Se publica después de guardar la cuenta de un ciudadano, sin transacción abierta. */
public record CuentaRegistrada(long usuarioId, String correo, Instant registradaEn) {

    /** Omite el correo para que no llegue a los logs. */
    @Override
    public String toString() {
        return "CuentaRegistrada[usuarioId=" + usuarioId + "]";
    }
}
