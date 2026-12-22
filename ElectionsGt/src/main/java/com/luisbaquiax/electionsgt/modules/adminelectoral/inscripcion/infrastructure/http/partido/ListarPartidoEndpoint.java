package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.consultar.ConsultarPartidos;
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
@Tag(name = "Partidos")
class ListarPartidoEndpoint {

    private final ConsultarPartidos consultarPartidos;

    @GetMapping("/api/elecciones/{codigo}/partidos")
    @SecurityRequirements
    @Operation(summary = "Lista los partidos aprobados")
    Pagina<PartidoPublicoResponse> listarAprobados(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return consultarPartidos.listarAprobados(codigo, solicitud)
                .convertir(PartidoPublicoResponse::desde);
    }

    @GetMapping("/api/solicitudes/partidos")
    @Operation(summary = "Lista partidos en cualquier estado; un ciudadano recibe los suyos")
    Pagina<PartidoResponse> listarSolicitudes(
            @Valid @ParameterObject FiltroEstadoRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return consultarPartidos.listarSolicitudes(
                        filtro.aEstado(),
                        SolicitanteHttp.desde(autenticacion),
                        solicitud)
                .convertir(PartidoResponse::desde);
    }
}
