package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

/** El representante no puede ser candidato de su propio partido. */
public class CandidateIsRepresentativeException extends BusinessRuleException {

    public static final String CODE = "candidato-es-representante";

    public CandidateIsRepresentativeException() {
        super(CODE, "El representante no puede ser candidato de su propio partido.");
    }
}
