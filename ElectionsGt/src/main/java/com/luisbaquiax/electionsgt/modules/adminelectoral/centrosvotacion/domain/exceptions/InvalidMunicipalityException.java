package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

/** El municipio no existe o no pertenece al departamento. */
public class InvalidMunicipalityException extends BusinessRuleException {

    public static final String CODE = "municipio-invalido";

    public InvalidMunicipalityException() {
        super(CODE, "El municipio no existe o no pertenece al departamento.");
    }
}
