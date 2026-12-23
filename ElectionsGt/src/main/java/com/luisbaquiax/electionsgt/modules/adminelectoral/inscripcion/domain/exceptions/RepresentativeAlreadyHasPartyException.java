package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Código {@value #CODE}. */
public class RepresentativeAlreadyHasPartyException extends ConflictException {

    public static final String CODE = "representante-con-partido";

    public RepresentativeAlreadyHasPartyException() {
        super(CODE, "Ya representa a un partido activo en la elección.");
    }
}
