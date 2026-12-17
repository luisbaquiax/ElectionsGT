package com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar;

import com.luisbaquiax.electionsgt.modules.users.domain.models.Rol;

import java.time.Instant;

public record AutenticarUsuarioResult(String token, Instant expiraEn, Rol rol) {

    @Override
    public String toString() {
        return "AutenticarUsuarioResult[expiraEn=" + expiraEn + ", rol=" + rol + "]";
    }
}
