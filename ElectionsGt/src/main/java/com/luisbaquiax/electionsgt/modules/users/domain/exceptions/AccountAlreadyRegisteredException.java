package com.luisbaquiax.electionsgt.modules.users.domain.exceptions;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;

/** Ya existe una cuenta con ese CUI, usuario o correo. */
public class AccountAlreadyRegisteredException extends ConflictException {

    public static final String CODE = "cuenta-ya-registrada";

    public AccountAlreadyRegisteredException() {
        super(CODE, "Ya existe una cuenta con esos datos.");
    }
}
