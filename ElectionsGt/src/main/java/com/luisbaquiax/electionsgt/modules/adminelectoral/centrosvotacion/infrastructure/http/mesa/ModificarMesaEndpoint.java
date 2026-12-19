package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.modificar.ModificarMesaUseCase;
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
@Tag(name = "Mesas")
class ModificarMesaEndpoint {

    private final ModificarMesaUseCase modificarMesa;

    @PutMapping("/api/elecciones/{codigo}/centros/{centro}/mesas/{mesa}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica la capacidad de una mesa en CONFIGURACION")
    MesaResponse modificar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @PathVariable("mesa") String mesa,
            @Valid @RequestBody ModificarMesaRequest request) {

        return MesaResponse.desde(
                modificarMesa.ejecutar(codigo, centro, mesa, request.capacidad()));
    }
}
