package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Ya existe una mesa con ese código en el centro. */
public class TableCodeTakenException extends ConflictException {

    public static final String CODE = "mesa-codigo-repetido";

    public TableCodeTakenException() {
        super(CODE, "Ya existe una mesa con ese código en el centro.");
    }
}
