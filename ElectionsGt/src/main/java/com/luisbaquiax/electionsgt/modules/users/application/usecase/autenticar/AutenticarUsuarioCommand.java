package com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar;

public record AutenticarUsuarioCommand(String username, String contrasena) {

    @Override
    public String toString() {
        return "AutenticarUsuarioCommand[datos omitidos]";
    }
}
