package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.consultar.ConsultarEleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class ConsultarEleccionEndpoint {

    private final ConsultarEleccion consultarEleccion;

    @GetMapping("/api/elecciones")
    @SecurityRequirements
    @Operation(summary = "Lista las elecciones, de la más reciente a la más antigua")
    Pagina<EleccionResponse> listar(@Valid @ParameterObject SolicitudPagina solicitud) {
        return consultarEleccion.listar(solicitud).convertir(EleccionResponse::desde);
    }

    @GetMapping("/api/elecciones/{codigo}")
    @SecurityRequirements
    @Operation(summary = "Consulta una elección y su calendario")
    EleccionResponse obtener(@PathVariable("codigo") String codigo) {
        return EleccionResponse.desde(consultarEleccion.obtener(codigo));
    }
}
