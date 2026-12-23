package com.luisbaquiax.electionsgt.modules.users.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** La contraseña no cumple la política de longitud. */
public class InvalidPasswordException extends ValidationException {

    public static final String CODE = "contrasena-invalida";

    public InvalidPasswordException(String detalle) {
        super(CODE, detalle);
    }
}
