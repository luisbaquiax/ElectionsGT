package com.luisbaquiax.electionsgt.modules.users.usecases.autenticar.http;

import java.time.Instant;

record AutenticarUsuarioResponse(String token, String tipo, Instant expiraEn, String rol) {

    @Override
    public String toString() {
        return "AutenticarUsuarioResponse[expiraEn=" + expiraEn + ", rol=" + rol + "]";
    }
}
