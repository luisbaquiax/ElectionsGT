package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

/** El municipio no tiene centros de votación en la elección. */
public class MunicipalityWithoutCentersException extends BusinessRuleException {

    public static final String CODE = "municipio-sin-centros";

    public MunicipalityWithoutCentersException() {
        super(CODE, "El municipio no tiene centros de votación en la elección.");
    }
}
