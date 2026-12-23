package com.luisbaquiax.electionsgt.modules.files.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** El contenido no corresponde a un tipo permitido para su uso. */
public class InvalidFileTypeException extends ValidationException {

    public static final String CODE = "archivo-tipo-invalido";

    public InvalidFileTypeException(String detalle) {
        super(CODE, detalle);
    }
}
