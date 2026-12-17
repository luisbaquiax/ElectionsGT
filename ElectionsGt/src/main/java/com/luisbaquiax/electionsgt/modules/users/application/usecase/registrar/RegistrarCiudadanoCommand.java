package com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar;

public record RegistrarCiudadanoCommand(String cui, String correo, String contrasena) {

    @Override
    public String toString() {
        return "RegistrarCiudadanoCommand[datos omitidos]";
    }
}
