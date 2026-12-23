package com.luisbaquiax.electionsgt.modules.users.usecases.registrar.http;

import java.time.Instant;

record RegistrarCiudadanoResponse(
        Long id,
        String username,
        String correo,
        String rol,
        Instant creadoEn) {
}
