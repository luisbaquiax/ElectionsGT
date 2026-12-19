package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.corregir.CorregirPartidoUseCase;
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
@Tag(name = "Partidos")
class CorregirPartidoEndpoint {

    private final CorregirPartidoUseCase corregirPartido;

    @PutMapping(
            path = "/api/partidos/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Corrige y reenvía un partido observado")
    PartidoResponse corregir(
            @PathVariable("id") long id,
            @Valid @ModelAttribute CorregirPartidoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return PartidoResponse.desde(corregirPartido.ejecutar(
                id,
                request.version(),
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
