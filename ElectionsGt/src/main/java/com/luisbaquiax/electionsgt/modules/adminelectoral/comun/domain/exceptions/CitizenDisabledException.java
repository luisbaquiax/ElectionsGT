package com.luisbaquiax.electionsgt.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;

/** El ciudadano está inhabilitado en el registro de ciudadanos. */
public class CitizenDisabledException extends BusinessRuleException {

    public static final String CODE = "ciudadano-inhabilitado";

    public CitizenDisabledException() {
        super(CODE, "El ciudadano está inhabilitado en el registro de ciudadanos.");
    }
}
