package com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar;

import com.luisbaquiax.electionsgt.modules.users.domain.models.Rol;

import java.time.Instant;

public record RegistrarCiudadanoResult(
        Long id,
        String username,
        String correo,
        Rol rol,
        Instant creadoEn) {
}
