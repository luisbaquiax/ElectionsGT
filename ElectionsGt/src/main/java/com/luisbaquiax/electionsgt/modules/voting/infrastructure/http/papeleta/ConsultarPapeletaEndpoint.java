package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.papeleta;

import com.luisbaquiax.electionsgt.modules.voting.application.usecase.papeleta.ConsultarPapeleta;
import com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.CiudadanoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class ConsultarPapeletaEndpoint {

    private final ConsultarPapeleta consultarPapeleta;

    @GetMapping("/api/elecciones/{codigo}/papeleta")
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Consulta las opciones del ciudadano autenticado")
    PapeletaResponse consultar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return PapeletaResponse.desde(consultarPapeleta.propia(
                codigo,
                CiudadanoHttp.desde(autenticacion)));
    }
}
