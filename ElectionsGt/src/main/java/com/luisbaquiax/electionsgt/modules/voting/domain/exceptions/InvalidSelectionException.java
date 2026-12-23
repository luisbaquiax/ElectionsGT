package com.luisbaquiax.electionsgt.modules.voting.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** Una selección no es una candidatura ni el voto en blanco, o es ambas. */
public class InvalidSelectionException extends ValidationException {

    public static final String CODE = "seleccion-invalida";

    public InvalidSelectionException() {
        super(CODE, "Elija una candidatura o el voto en blanco en cada cargo.");
    }
}
