package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;

/**
 * Candidatura aprobada.
 *
 * @param municipio nulo en PRESIDENCIA
 */
public record CandidaturaResumen(
        long id,
        Cargo cargo,
        String municipio,
        String nombre,
        String partido,
        String siglas,
        long fotografiaId) {
}
