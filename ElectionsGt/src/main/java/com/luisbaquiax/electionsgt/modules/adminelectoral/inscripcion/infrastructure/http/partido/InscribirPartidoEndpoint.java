package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.inscribir.InscribirPartidoUseCase;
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
@Tag(name = "Partidos")
class InscribirPartidoEndpoint {

    private final InscribirPartidoUseCase inscribirPartido;

    @PostMapping(
            path = "/api/elecciones/{codigo}/partidos",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Inscribe un partido; quien lo inscribe es su representante")
    PartidoResponse inscribir(
            @PathVariable("codigo") String codigo,
            @Valid @ModelAttribute InscribirPartidoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return PartidoResponse.desde(inscribirPartido.ejecutar(
                codigo,
                request.aComando(),
                SolicitanteHttp.desde(autenticacion)));
    }
}
