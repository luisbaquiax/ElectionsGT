package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.corregir.CorregirCandidaturaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class CorregirCandidaturaEndpoint {

    private final CorregirCandidaturaUseCase corregirCandidatura;

    @PutMapping(
            path = "/api/candidaturas/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Corrige y reenvía una candidatura observada")
    CandidaturaResponse corregir(
            @PathVariable("id") long id,
            @Valid @ModelAttribute CorregirCandidaturaRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return CandidaturaResponse.desde(corregirCandidatura.ejecutar(
                id,
                request.version(),
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
