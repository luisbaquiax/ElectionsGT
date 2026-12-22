package com.luisbaquiax.electionsgt.modules.voting.domain.models;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;

/**
 * Votos de una opción sumados en un municipio.
 *
 * @param candidaturaId nulo es voto en blanco
 */
public record VotosMunicipio(Cargo cargo, String municipio, Long candidaturaId, long votos) {
}
