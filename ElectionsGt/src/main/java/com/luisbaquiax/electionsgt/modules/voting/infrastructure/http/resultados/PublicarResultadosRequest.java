package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

record PublicarResultadosRequest(
        @NotNull(message = "El estado es obligatorio.")
        @Pattern(regexp = "PRELIMINAR|DEFINITIVO", message = "Use PRELIMINAR o DEFINITIVO.")
        String estado) {

    EstadoPublicacion aEstado() {
        return EstadoPublicacion.valueOf(estado);
    }
}
