package com.luisbaquiax.electionsgt.modules.users.infrastructure.http.registrar;

import java.time.Instant;

record RegistrarCiudadanoResponse(
        Long id,
        String username,
        String correo,
        String rol,
        Instant creadoEn) {
}
