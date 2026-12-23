package com.luisbaquiax.electionsgt.modules.files.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** El archivo supera el tamaño permitido para su uso. */
public class FileTooLargeException extends ValidationException {

    public static final String CODE = "archivo-demasiado-grande";

    public FileTooLargeException(int megabytes) {
        super(CODE, "El archivo supera el máximo de " + megabytes + " MB.");
    }
}
