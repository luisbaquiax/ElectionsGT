package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.VerificarResultados;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Resultados")
class VerificarResultadosEndpoint {

    private final VerificarResultados verificarResultados;

    @GetMapping("/api/elecciones/{codigo}/resultados/verificacion")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Compara los votos contados con las papeletas aceptadas")
    VerificacionResponse verificar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return VerificacionResponse.desde(verificarResultados.verificar(codigo, solicitud));
    }
}
