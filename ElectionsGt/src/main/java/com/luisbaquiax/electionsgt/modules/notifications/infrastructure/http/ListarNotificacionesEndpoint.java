package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.consultar.ConsultarNotificaciones;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Notificaciones")
class ListarNotificacionesEndpoint {

    private final ConsultarNotificaciones consultarNotificaciones;

    @GetMapping("/api/notificaciones")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista las notificaciones y el estado de su envío")
    Pagina<NotificacionResponse> listar(
            @Valid @ParameterObject FiltroNotificacionesRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return consultarNotificaciones.listar(filtro.aEstado(), solicitud)
                .convertir(NotificacionResponse::desde);
    }
}
