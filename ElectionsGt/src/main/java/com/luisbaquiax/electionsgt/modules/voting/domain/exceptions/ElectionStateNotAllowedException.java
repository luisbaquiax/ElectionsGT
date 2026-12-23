package com.luisbaquiax.electionsgt.modules.voting.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Solo se vota con la elección ABIERTA. */
public class ElectionStateNotAllowedException extends ConflictException {

    public static final String CODE = "eleccion-estado-no-permitido";

    public ElectionStateNotAllowedException(EstadoEleccion actual) {
        super(
                CODE,
                "La elección está en " + actual
                        + " y solo se vota en " + EstadoEleccion.ABIERTA + ".");
    }
}
