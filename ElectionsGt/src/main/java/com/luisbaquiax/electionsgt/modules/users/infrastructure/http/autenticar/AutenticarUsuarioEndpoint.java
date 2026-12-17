package com.luisbaquiax.electionsgt.modules.users.infrastructure.http.autenticar;

import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioCommand;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioResult;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.autenticar.AutenticarUsuarioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Acceso")
class AutenticarUsuarioEndpoint {

    private final AutenticarUsuarioUseCase autenticarUsuario;

    @PostMapping("/api/auth/login")
    @SecurityRequirements
    @Operation(summary = "Inicia sesión y devuelve un token Bearer")
    AutenticarUsuarioResponse autenticar(@Valid @RequestBody AutenticarUsuarioRequest request) {
        AutenticarUsuarioResult sesion = autenticarUsuario.ejecutar(
                new AutenticarUsuarioCommand(request.username(), request.contrasena()));
        return new AutenticarUsuarioResponse(
                sesion.token(),
                "Bearer",
                sesion.expiraEn(),
                sesion.rol().name());
    }
}
