package com.luisbaquiax.electionsgt.modules.voting.domain.models;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;

/** Compara las papeletas aceptadas con los votos contados de un cargo. */
public record TotalAmbito(
        Cargo cargo,
        Nivel nivel,
        String departamento,
        String municipio,
        long papeletas,
        long votos) {

    public boolean coincide() {
        return papeletas == votos;
    }
}
