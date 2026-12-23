package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Ya está empadronado en la elección. */
public class AlreadyRegisteredToVoteException extends ConflictException {

    public static final String CODE = "ya-empadronado";

    public AlreadyRegisteredToVoteException() {
        super(CODE, "Ya está empadronado en la elección.");
    }
}
