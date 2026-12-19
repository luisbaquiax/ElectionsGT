package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/**
 * Se publica dentro de la transacción que inscribe o corrige una candidatura, que queda
 * PENDIENTE.
 *
 * @param nombre        nombre del candidato
 * @param municipio     código de RENAP; nulo para presidencia
 * @param representante a quien se notifica
 * @param anterior      nulo si es una solicitud nueva
 */
public record CandidaturaEnviada(
        long candidaturaId,
        String nombre,
        Cargo cargo,
        String municipio,
        Cui representante,
        EstadoSolicitud anterior,
        Instant enviadaEn) {

    /** Omite al candidato y al representante para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "CandidaturaEnviada[candidaturaId=" + candidaturaId
                + ", anterior=" + anterior + "]";
    }
}
