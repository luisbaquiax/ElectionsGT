package com.luisbaquiax.electionsgt.modules.users.usecases.precargar.application;

import com.luisbaquiax.electionsgt.modules.users.domain.models.Rol;

public record PrecargarPersonalCommand(
        String username,
        String correo,
        String contrasena,
        Rol rol) {

    @Override
    public String toString() {
        return "PrecargarPersonalCommand[username=" + username + ", rol=" + rol + "]";
    }
}
