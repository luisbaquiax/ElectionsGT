package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** Código {@value #CODE}. */
public class ElectionNotFoundException extends NotFoundException {

    public static final String CODE = "eleccion-no-encontrada";

    public ElectionNotFoundException() {
        super(CODE, "La elección no existe.");
    }
}
