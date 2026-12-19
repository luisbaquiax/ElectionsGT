package com.luisbaquiax.electionsgt.modules.voting.domain.models;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;

/**
 * Votos de una opción en un ámbito.
 *
 * @param candidaturaId nulo es voto en blanco
 */
public record Conteo(
        Cargo cargo,
        Nivel nivel,
        String departamento,
        String municipio,
        Long candidaturaId,
        long votos) {
}
