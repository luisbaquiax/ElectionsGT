package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Aún no llega la fecha de la transición. */
public class TransitionOutOfDateException extends ConflictException {

    public static final String CODE = "transicion-fuera-de-fecha";

    public TransitionOutOfDateException(String pendiente) {
        super(CODE, pendiente);
    }
}
