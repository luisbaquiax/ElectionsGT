package com.luisbaquiax.electionsgt.modules.voting.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** La jornada de votación ya terminó. */
public class VotingClosedException extends ConflictException {

    public static final String CODE = "jornada-finalizada";

    public VotingClosedException() {
        super(CODE, "La jornada de votación terminó.");
    }
}
