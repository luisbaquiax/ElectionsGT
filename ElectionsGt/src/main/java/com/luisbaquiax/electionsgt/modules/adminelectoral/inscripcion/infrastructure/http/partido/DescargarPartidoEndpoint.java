package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.consultar.ConsultarPartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.solicitud.ArchivoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Partidos")
class DescargarPartidoEndpoint {

    private final ConsultarPartidos consultarPartidos;

    @GetMapping("/api/partidos/{id}/logotipo")
    @Operation(summary = "Descarga el logotipo, aunque el partido no esté aprobado")
    ResponseEntity<byte[]> logotipo(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return ArchivoHttp.descargar(
                consultarPartidos.abrirLogotipo(id, SolicitanteHttp.desde(autenticacion)));
    }

    @GetMapping("/api/partidos/{id}/documento")
    @Operation(summary = "Descarga la documentación del partido")
    ResponseEntity<byte[]> documento(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return ArchivoHttp.descargar(
                consultarPartidos.abrirDocumentacion(id, SolicitanteHttp.desde(autenticacion)));
    }
}
