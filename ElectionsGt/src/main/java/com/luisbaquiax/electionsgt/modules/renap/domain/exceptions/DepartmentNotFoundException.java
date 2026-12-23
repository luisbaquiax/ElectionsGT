package com.luisbaquiax.electionsgt.modules.renap.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** El código de departamento no está en el catálogo de RENAP. */
public class DepartmentNotFoundException extends NotFoundException {

    public static final String CODE = "departamento-no-encontrado";

    public DepartmentNotFoundException() {
        super(CODE, "El departamento no existe.");
    }
}
