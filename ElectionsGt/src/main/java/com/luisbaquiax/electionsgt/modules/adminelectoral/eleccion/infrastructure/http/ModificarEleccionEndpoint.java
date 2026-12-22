package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.DatosEleccionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.modificar.ModificarEleccionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class ModificarEleccionEndpoint {

    private final ModificarEleccionUseCase modificarEleccion;

    @PutMapping("/api/elecciones/{codigo}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica el nombre y el calendario en CONFIGURACION")
    EleccionResponse modificar(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody ModificarEleccionRequest request) {

        DatosEleccionCommand datos = new DatosEleccionCommand(
                codigo,
                request.nombre(),
                request.calendario().aDominio());
        return EleccionResponse.desde(modificarEleccion.ejecutar(datos, request.version()));
    }
}
