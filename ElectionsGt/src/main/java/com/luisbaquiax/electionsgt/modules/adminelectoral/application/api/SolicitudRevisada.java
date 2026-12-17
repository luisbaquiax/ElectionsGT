package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.time.Instant;

/**
 * Se publica dentro de la transacción en la que un revisor resuelve una solicitud.
 *
 * @param nombre        nombre del partido o del candidato
 * @param representante a quien se notifica
 * @param motivo        nulo si se aprobó sin comentarios
 */
public record SolicitudRevisada(
        TipoTramite tramite,
        long solicitudId,
        String nombre,
        Cui representante,
        EstadoSolicitud estado,
        String motivo,
        Instant revisadaEn) {

    /** Omite el nombre y el motivo para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "SolicitudRevisada[tramite=" + tramite + ", solicitudId=" + solicitudId
                + ", estado=" + estado + "]";
    }
}
