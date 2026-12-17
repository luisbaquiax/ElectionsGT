package com.luisbaquiax.electionsgt.modules.voting.domain.models;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/** Quién votó y en qué mesa. Nunca qué votó. */
public record Participacion(long eleccionId, Cui ciudadano, long mesaId, Instant votadoEn) {

    @Override
    public String toString() {
        return "Participacion[eleccionId=" + eleccionId + "]";
    }
}
