package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.cambiarestado.CambiarEstadoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class CambiarEstadoEleccionEndpoint {

    private final CambiarEstadoUseCase cambiarEstado;

    @PostMapping("/api/elecciones/{codigo}/transiciones")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Pasa la elección a PROGRAMADA, ABIERTA o CERRADA")
    EleccionResponse cambiar(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody CambiarEstadoRequest request) {

        return EleccionResponse.desde(cambiarEstado.ejecutar(codigo, request.estado()));
    }
}
