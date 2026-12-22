package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.consultar.ConsultarCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.FiltroEstadoRequest;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Candidaturas")
class ListarCandidaturaEndpoint {

    private final ConsultarCandidaturas consultarCandidaturas;

    @GetMapping("/api/elecciones/{codigo}/candidaturas")
    @SecurityRequirements
    @Operation(summary = "Lista las candidaturas aprobadas")
    Pagina<CandidaturaPublicaResponse> listarAprobadas(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject FiltroCandidaturasRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return consultarCandidaturas.listarAprobadas(
                        codigo,
                        filtro.aCargo(),
                        filtro.municipio(),
                        solicitud)
                .convertir(CandidaturaPublicaResponse::desde);
    }

    @GetMapping("/api/solicitudes/candidaturas")
    @Operation(summary = "Lista candidaturas en cualquier estado; un ciudadano recibe las suyas")
    Pagina<CandidaturaResponse> listarSolicitudes(
            @Valid @ParameterObject FiltroEstadoRequest estado,
            @Valid @ParameterObject FiltroCandidaturasRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return consultarCandidaturas.listarSolicitudes(
                        estado.aEstado(),
                        filtro.aCargo(),
                        filtro.municipio(),
                        SolicitanteHttp.desde(autenticacion),
                        solicitud)
                .convertir(CandidaturaResponse::desde);
    }
}
