package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** La mesa no existe en el centro. */
public class TableNotFoundException extends NotFoundException {

    public static final String CODE = "mesa-no-encontrada";

    public TableNotFoundException() {
        super(CODE, "La mesa no existe en el centro.");
    }
}
