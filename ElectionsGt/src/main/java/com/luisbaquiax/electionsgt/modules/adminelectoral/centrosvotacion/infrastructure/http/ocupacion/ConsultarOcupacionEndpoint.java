package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.ocupacion;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.ocupacion.ConsultarOcupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Padrón")
class ConsultarOcupacionEndpoint {

    private final ConsultarOcupacion consultarOcupacion;

    @GetMapping("/api/elecciones/{codigo}/ocupacion")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Ocupación por departamento, municipio, centro o mesa")
    Pagina<OcupacionResponse> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject FiltroOcupacionRequest filtro,
            @Valid @ParameterObject SolicitudPagina solicitud) {

        return consultarOcupacion.listar(codigo, filtro.aNivel(), filtro.aFiltro(), solicitud)
                .convertir(OcupacionResponse::desde);
    }
}
