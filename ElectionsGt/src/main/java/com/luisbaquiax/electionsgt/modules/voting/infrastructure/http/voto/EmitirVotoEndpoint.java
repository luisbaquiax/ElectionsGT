package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.voto;

import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.voto.EmitirVotoUseCase;
import com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.CiudadanoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class EmitirVotoEndpoint {

    private final EmitirVotoUseCase emitirVoto;

    @PostMapping("/api/elecciones/{codigo}/votos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Emite la papeleta del ciudadano autenticado, una sola vez")
    VotoResponse votar(
            @PathVariable("codigo") String codigo,
            @RequestBody EmitirVotoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        Instant aceptadoEn = emitirVoto.ejecutar(request.aComando(
                codigo,
                CiudadanoHttp.desde(autenticacion)));
        return new VotoResponse(codigo, HoraGuatemala.desde(aceptadoEn));
    }
}
