package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/**
 * Conserva el municipio y la habilitación verificados en RENAP. El id es nulo hasta guardarlo.
 *
 * @param verificadoEn cuándo respondió RENAP
 */
public record Empadronamiento(
        Long id,
        long eleccionId,
        Cui ciudadano,
        long mesaId,
        String municipio,
        boolean habilitado,
        Instant verificadoEn,
        Instant registradoEn) {
}
