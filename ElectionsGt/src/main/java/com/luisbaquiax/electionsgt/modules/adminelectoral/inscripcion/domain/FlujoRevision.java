package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ValidationException;

/** Reglas de revisión comunes a partidos y candidaturas. */
public final class FlujoRevision {

    private FlujoRevision() {
    }

    /** Solo una solicitud observada puede corregirse. */
    public static void exigirEditable(EstadoSolicitud actual) {
        if (actual != EstadoSolicitud.OBSERVADO)
            throw new ConflictException(
                    "solicitud-no-editable",
                    "La solicitud está en " + actual + " y solo se corrige en OBSERVADO.");
    }

    public static void exigirRevisable(EstadoSolicitud actual, EstadoSolicitud destino) {
        if (actual != EstadoSolicitud.PENDIENTE || destino == EstadoSolicitud.PENDIENTE)
            throw new ConflictException(
                    "revision-no-permitida",
                    "Un revisor no puede pasar una solicitud de " + actual
                            + " a " + destino + ".");
    }

    /** Evita resolver o corregir sobre datos distintos de los que se consultaron. */
    public static void exigirVersion(long actual, long leida) {
        if (actual != leida)
            throw modificacionConcurrente();
    }

    public static void exigirMotivo(EstadoSolicitud destino, String motivo) {
        boolean obligatorio = destino == EstadoSolicitud.OBSERVADO
                || destino == EstadoSolicitud.RECHAZADO;
        if (obligatorio && (motivo == null || motivo.isBlank()))
            throw new ValidationException(
                    "motivo-obligatorio",
                    "Debe indicar el motivo para observar o rechazar.");
    }

    public static ConflictException modificacionConcurrente() {
        return new ConflictException(
                "modificacion-concurrente",
                "La solicitud cambió desde que la consultó. Vuelva a consultarla.");
    }
}
