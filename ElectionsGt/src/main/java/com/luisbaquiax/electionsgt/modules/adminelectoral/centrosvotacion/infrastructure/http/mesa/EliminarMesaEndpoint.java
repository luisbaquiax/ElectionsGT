package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.eliminar.EliminarMesaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Mesas")
class EliminarMesaEndpoint {

    private final EliminarMesaUseCase eliminarMesa;

    @DeleteMapping("/api/elecciones/{codigo}/centros/{centro}/mesas/{mesa}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Elimina una mesa en CONFIGURACION")
    void eliminar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @PathVariable("mesa") String mesa) {

        eliminarMesa.ejecutar(codigo, centro, mesa);
    }
}
