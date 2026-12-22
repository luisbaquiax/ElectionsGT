package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.crear.CrearEleccionUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.DatosEleccionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class CrearEleccionEndpoint {

    private final CrearEleccionUseCase crearEleccion;

    @PostMapping("/api/elecciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Crea una elección en CONFIGURACION")
    EleccionResponse crear(@Valid @RequestBody CrearEleccionRequest request) {
        return EleccionResponse.desde(crearEleccion.ejecutar(new DatosEleccionCommand(
                request.codigo(),
                request.nombre(),
                request.calendario().aDominio())));
    }
}
