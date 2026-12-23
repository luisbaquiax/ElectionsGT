package com.luisbaquiax.electionsgt.modules.files.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** El archivo no tiene contenido. */
public class EmptyFileException extends ValidationException {

    public static final String CODE = "archivo-vacio";

    public EmptyFileException() {
        super(CODE, "El archivo está vacío.");
    }
}
