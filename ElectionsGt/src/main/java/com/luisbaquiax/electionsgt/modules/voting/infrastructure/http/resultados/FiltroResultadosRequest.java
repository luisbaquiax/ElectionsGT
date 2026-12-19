package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import jakarta.validation.constraints.Pattern;

/** Sin filtros, incluye ambos cargos en todos sus niveles. */
record FiltroResultadosRequest(
        @Pattern(regexp = "PRESIDENCIA|ALCALDIA", message = "Use PRESIDENCIA o ALCALDIA.")
        String cargo,

        @Pattern(
                regexp = "NACIONAL|DEPARTAMENTAL|MUNICIPAL",
                message = "Use NACIONAL, DEPARTAMENTAL o MUNICIPAL.")
        String nivel,

        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {

    FiltroResultados aFiltro() {
        return new FiltroResultados(
                cargo == null ? null : Cargo.valueOf(cargo),
                nivel == null ? null : Nivel.valueOf(nivel),
                departamento,
                municipio);
    }
}
