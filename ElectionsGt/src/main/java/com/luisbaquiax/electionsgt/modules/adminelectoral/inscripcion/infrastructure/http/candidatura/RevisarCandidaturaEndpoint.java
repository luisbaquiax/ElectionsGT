package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.revisar.RevisarCandidaturaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.RevisionRequest;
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
@Tag(name = "Candidaturas")
class RevisarCandidaturaEndpoint {

    private final RevisarCandidaturaUseCase revisarCandidatura;

    @PostMapping("/api/candidaturas/{id}/revisiones")
    @PreAuthorize("hasRole('REVISOR_ELECTORAL')")
    @Operation(summary = "Aprueba, observa o rechaza una candidatura pendiente")
    CandidaturaResponse revisar(
            @PathVariable("id") long id,
            @Valid @RequestBody RevisionRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return CandidaturaResponse.desde(revisarCandidatura.ejecutar(
                id,
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
