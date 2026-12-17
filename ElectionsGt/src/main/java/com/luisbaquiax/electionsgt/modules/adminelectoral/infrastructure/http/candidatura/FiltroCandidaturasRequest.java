package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.http.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import jakarta.validation.constraints.Pattern;

record FiltroCandidaturasRequest(
        @Pattern(regexp = "PRESIDENCIA|ALCALDIA", message = "Use PRESIDENCIA o ALCALDIA.")
        String cargo,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {

    Cargo aCargo() {
        return cargo == null ? null : Cargo.valueOf(cargo);
    }
}
