package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/**
 * Se publica dentro de la transacción que inscribe o corrige un partido, que queda PENDIENTE.
 *
 * @param representante a quien se notifica
 * @param anterior      nulo si es una solicitud nueva
 */
public record PartidoEnviado(
        long partidoId,
        String nombre,
        String siglas,
        Cui representante,
        EstadoSolicitud anterior,
        Instant enviadoEn) {

    /** Omite el nombre y al representante para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "PartidoEnviado[partidoId=" + partidoId + ", anterior=" + anterior + "]";
    }
}
