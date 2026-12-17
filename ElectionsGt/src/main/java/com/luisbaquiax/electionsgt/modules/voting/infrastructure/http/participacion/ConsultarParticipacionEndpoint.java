package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.participacion;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.participacion.ConsultarParticipacion;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class ConsultarParticipacionEndpoint {

    private final ConsultarParticipacion consultarParticipacion;

    @GetMapping("/api/elecciones/{codigo}/participacion")
    @Operation(summary = "Participación y abstención por ámbito, desde la apertura")
    Pagina<ParticipacionResponse> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject FiltroParticipacionRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return consultarParticipacion.listar(codigo, filtro.aFiltro(), solicitud)
                .convertir(ParticipacionResponse::desde);
    }
}
