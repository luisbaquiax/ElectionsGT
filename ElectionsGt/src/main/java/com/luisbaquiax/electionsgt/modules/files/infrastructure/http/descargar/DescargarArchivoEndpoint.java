package com.luisbaquiax.electionsgt.modules.files.infrastructure.http.descargar;

import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.files.application.usecase.consultar.ConsultarArchivo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** El nombre original no se devuelve: puede contener datos personales. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Archivos")
class DescargarArchivoEndpoint {

    private final ConsultarArchivo archivos;

    /** Spring Security agrega {@code X-Content-Type-Options: nosniff} a toda respuesta. */
    @GetMapping("/api/archivos/{id}")
    @SecurityRequirements
    @Operation(summary = "Descarga una imagen pública")
    ResponseEntity<byte[]> descargar(@PathVariable("id") long id) {
        ArchivoContenido archivo = archivos.abrirPublico(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.tipoContenido()))
                .body(archivo.contenido());
    }
}
