package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.candidatura.ConsultarCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.solicitud.SolicitanteHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class ConsultarCandidaturaEndpoint {

    private final ConsultarCandidaturas consultarCandidaturas;

    @GetMapping("/api/candidaturas/{id}")
    @Operation(summary = "Consulta una candidatura y su historial")
    CandidaturaResponse obtener(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return CandidaturaResponse.desde(
                consultarCandidaturas.obtener(id, SolicitanteHttp.desde(autenticacion)));
    }
}
