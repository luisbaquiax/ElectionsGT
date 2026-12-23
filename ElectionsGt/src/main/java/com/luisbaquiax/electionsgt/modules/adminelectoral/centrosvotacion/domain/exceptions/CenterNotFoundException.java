package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** El centro no existe en la elección. */
public class CenterNotFoundException extends NotFoundException {

    public static final String CODE = "centro-no-encontrado";

    public CenterNotFoundException() {
        super(CODE, "El centro no existe en la elección.");
    }
}
