package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.reintentar.ReintentarNotificacionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Notificaciones")
class ReintentarNotificacionEndpoint {

    private final ReintentarNotificacionUseCase reintentarNotificacion;

    @PostMapping("/api/notificaciones/{id}/reintentos")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Vuelve a enviar una notificación FALLIDA")
    NotificacionResponse reintentar(@PathVariable("id") long id) {
        return NotificacionResponse.desde(reintentarNotificacion.ejecutar(id));
    }
}
