package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.http.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application.EmpadronarCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application.EmpadronarResult;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application.EmpadronarUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Padrón")
class EmpadronarEndpoint {

    private final EmpadronarUseCase useCase;

    @PostMapping("/api/elecciones/{codigo}/empadronamiento")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Empadrona al ciudadano autenticado y le asigna una mesa")
    EmpadronarResponse empadronar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {
        EmpadronarResult result = useCase.ejecutar(new EmpadronarCommand(
                codigo,
                SolicitanteHttp.desde(autenticacion).cui()));
        return EmpadronarHttpMapper.aResponse(result);
    }
}
