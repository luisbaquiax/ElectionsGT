package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** La solicitud solo se corrige en OBSERVADO. */
public class RequestNotEditableException extends ConflictException {

    public static final String CODE = "solicitud-no-editable";

    public RequestNotEditableException(EstadoSolicitud actual) {
        super(CODE, "La solicitud está en " + actual + " y solo se corrige en OBSERVADO.");
    }
}
