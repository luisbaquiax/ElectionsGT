package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.infrastructure.SolicitanteHttp;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.consultar.ConsultarCandidaturas;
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
@Tag(name = "Candidaturas")
class DescargarCandidaturaEndpoint {

    private final ConsultarCandidaturas consultarCandidaturas;

    @GetMapping("/api/candidaturas/{id}/fotografia")
    @Operation(summary = "Descarga la fotografía, aunque la candidatura no esté aprobada")
    ResponseEntity<byte[]> fotografia(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return ArchivoHttp.descargar(
                consultarCandidaturas.abrirFotografia(id, SolicitanteHttp.desde(autenticacion)));
    }

    @GetMapping("/api/candidaturas/{id}/documento")
    @Operation(summary = "Descarga el documento legal")
    ResponseEntity<byte[]> documento(
            @PathVariable("id") long id,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        return ArchivoHttp.descargar(
                consultarCandidaturas.abrirDocumento(id, SolicitanteHttp.desde(autenticacion)));
    }
}
