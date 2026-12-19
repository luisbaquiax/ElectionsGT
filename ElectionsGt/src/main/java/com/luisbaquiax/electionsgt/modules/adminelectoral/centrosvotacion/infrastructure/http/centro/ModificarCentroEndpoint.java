package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.centro;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.DatosCentroCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.modificar.ModificarCentroUseCase;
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
@Tag(name = "Centros de votación")
class ModificarCentroEndpoint {

    private final ModificarCentroUseCase modificarCentro;

    @PutMapping("/api/elecciones/{codigo}/centros/{centro}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica un centro en CONFIGURACION")
    CentroResponse modificar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @Valid @RequestBody ModificarCentroRequest request) {

        return CentroResponse.desde(modificarCentro.ejecutar(new DatosCentroCommand(
                codigo,
                centro,
                request.nombre(),
                request.direccion(),
                request.departamento(),
                request.municipio())));
    }
}
