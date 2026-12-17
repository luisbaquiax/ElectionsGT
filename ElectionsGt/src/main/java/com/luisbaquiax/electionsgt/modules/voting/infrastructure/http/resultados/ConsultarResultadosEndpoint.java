package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.ConsultarResultados;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.ExportarResultadosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.accept.HeaderContentNegotiationStrategy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.NativeWebRequest;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Resultados")
class ConsultarResultadosEndpoint {

    private final HeaderContentNegotiationStrategy cabeceraAccept =
            new HeaderContentNegotiationStrategy();
    private final ConsultarResultados consultarResultados;
    private final ExportarResultadosUseCase exportarResultados;

    /**
     * Un solo método para ambos formatos: con dos, Spring no sabría cuál elegir cuando el
     * cliente acepta cualquiera. Otro tipo responde 406 por {@code produces}.
     */
    @GetMapping(
            value = "/api/elecciones/{codigo}/resultados",
            produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_PDF_VALUE})
    @Operation(summary = "Resultados publicados en JSON, o en PDF si son definitivos")
    @ApiResponse(responseCode = "200", content = {
            @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ResultadosResponse.class)),
            @Content(
                    mediaType = MediaType.APPLICATION_PDF_VALUE,
                    schema = @Schema(type = "string", format = "binary"))})
    ResponseEntity<?> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject FiltroResultadosRequest request,
            @Valid @ParameterObject SolicitudPagina solicitud,
            NativeWebRequest peticion) throws HttpMediaTypeNotAcceptableException {

        FiltroResultados filtro = request.aFiltro();
        if (prefierePdf(cabeceraAccept.resolveMediaTypes(peticion)))
            return pdf(codigo, exportarResultados.ejecutar(codigo, filtro));
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ResultadosResponse.desde(
                        consultarResultados.publicados(codigo, filtro),
                        solicitud));
    }

    /** Los tipos llegan en orden de preferencia; si admite ambos a la vez, se entrega JSON. */
    private static boolean prefierePdf(List<MediaType> aceptados) {
        for (MediaType aceptado : aceptados) {
            if (aceptado.isCompatibleWith(MediaType.APPLICATION_JSON))
                return false;
            if (aceptado.isCompatibleWith(MediaType.APPLICATION_PDF))
                return true;
        }
        return false;
    }

    private static ResponseEntity<byte[]> pdf(String codigo, byte[] contenido) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("resultados-" + codigo + ".pdf")
                        .build()
                        .toString())
                .body(contenido);
    }
}
