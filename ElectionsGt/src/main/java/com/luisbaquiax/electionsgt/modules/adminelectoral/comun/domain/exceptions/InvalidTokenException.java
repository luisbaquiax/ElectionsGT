package com.luisbaquiax.electionsgt.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.UnauthenticatedException;

/** El token de un ciudadano no trae su CUI. */
public class InvalidTokenException extends UnauthenticatedException {

    public static final String CODE = "token-invalido";

    public InvalidTokenException() {
        super(CODE, "El token no identifica al ciudadano.");
    }
}
