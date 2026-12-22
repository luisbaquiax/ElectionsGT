package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.inscribir.InscribirCandidaturaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class InscribirCandidaturaEndpoint {

    private final InscribirCandidaturaUseCase inscribirCandidatura;

    @PostMapping(
            path = "/api/elecciones/{codigo}/candidaturas",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Inscribe una candidatura del partido que representa")
    CandidaturaResponse inscribir(
            @PathVariable("codigo") String codigo,
            @Valid @ModelAttribute InscribirCandidaturaRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return CandidaturaResponse.desde(inscribirCandidatura.ejecutar(
                codigo,
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
