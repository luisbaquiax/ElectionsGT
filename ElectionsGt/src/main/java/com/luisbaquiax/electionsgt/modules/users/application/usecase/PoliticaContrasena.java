package com.luisbaquiax.electionsgt.modules.users.application.usecase;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

import java.nio.charset.StandardCharsets;

/** Reglas de toda contraseña nueva, sea de un ciudadano o del personal precargado. */
public final class PoliticaContrasena {

    private static final int CARACTERES_MINIMOS = 8;

    /** BCrypt no admite más: el límite es en bytes, y una tilde ocupa dos. */
    private static final int BYTES_MAXIMOS = 72;

    private PoliticaContrasena() {
    }

    public static void validar(String contrasena) {
        if (contrasena == null
                || contrasena.isBlank()
                || contrasena.length() < CARACTERES_MINIMOS)
            throw new ValidationException(
                    "contrasena-invalida",
                    "La contraseña debe tener al menos 8 caracteres.");
        if (contrasena.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS)
            throw new ValidationException(
                    "contrasena-invalida",
                    "La contraseña no puede superar 72 bytes.");
    }
}
