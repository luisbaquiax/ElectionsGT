package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.http.centro;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.eliminar.EliminarCentroUseCase;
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
@Tag(name = "Centros de votación")
class EliminarCentroEndpoint {

    private final EliminarCentroUseCase eliminarCentro;

    @DeleteMapping("/api/elecciones/{codigo}/centros/{centro}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Elimina un centro y sus mesas en CONFIGURACION")
    void eliminar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro) {

        eliminarCentro.ejecutar(codigo, centro);
    }
}
