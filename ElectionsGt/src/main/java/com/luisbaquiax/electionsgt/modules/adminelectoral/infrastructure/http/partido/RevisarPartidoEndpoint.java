package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.partido.RevisarPartidoUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.solicitud.RevisionRequest;
import com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.solicitud.SolicitanteHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class RevisarPartidoEndpoint {

    private final RevisarPartidoUseCase revisarPartido;

    @PostMapping("/api/partidos/{id}/revisiones")
    @PreAuthorize("hasRole('REVISOR_ELECTORAL')")
    @Operation(summary = "Aprueba, observa o rechaza un partido pendiente")
    PartidoResponse revisar(
            @PathVariable("id") long id,
            @Valid @RequestBody RevisionRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return PartidoResponse.desde(revisarPartido.ejecutar(
                id,
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
