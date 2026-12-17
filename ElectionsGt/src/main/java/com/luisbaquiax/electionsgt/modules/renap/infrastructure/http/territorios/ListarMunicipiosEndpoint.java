package com.luisbaquiax.electionsgt.modules.renap.infrastructure.http.territorios;

import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Territorios")
class ListarMunicipiosEndpoint {

    private final ITerritorioLookup territorios;

    @GetMapping("/api/departamentos/{codigo}/municipios")
    @SecurityRequirements
    @Operation(summary = "Lista los municipios de un departamento")
    List<MunicipioResponse> listar(@PathVariable("codigo") String codigo) {
        return territorios.listarMunicipios(codigo).stream()
                .map(municipio -> new MunicipioResponse(
                        municipio.codigo(),
                        municipio.nombre(),
                        municipio.codigoDepartamento()))
                .toList();
    }
}
