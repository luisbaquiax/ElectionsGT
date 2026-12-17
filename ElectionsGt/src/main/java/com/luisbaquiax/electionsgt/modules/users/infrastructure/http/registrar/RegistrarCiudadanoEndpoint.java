package com.luisbaquiax.electionsgt.modules.users.infrastructure.http.registrar;

import com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar.RegistrarCiudadanoCommand;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar.RegistrarCiudadanoResult;
import com.luisbaquiax.electionsgt.modules.users.application.usecase.registrar.RegistrarCiudadanoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Acceso")
class RegistrarCiudadanoEndpoint {

    private final RegistrarCiudadanoUseCase registrarCiudadano;

    @PostMapping("/api/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registra la cuenta de un ciudadano habilitado en RENAP")
    RegistrarCiudadanoResponse registrar(@Valid @RequestBody RegistrarCiudadanoRequest request) {
        RegistrarCiudadanoResult cuenta = registrarCiudadano.ejecutar(
                new RegistrarCiudadanoCommand(
                        request.cui(),
                        request.correo(),
                        request.contrasena()));
        return new RegistrarCiudadanoResponse(
                cuenta.id(),
                cuenta.username(),
                cuenta.correo(),
                cuenta.rol().name(),
                cuenta.creadoEn());
    }
}
