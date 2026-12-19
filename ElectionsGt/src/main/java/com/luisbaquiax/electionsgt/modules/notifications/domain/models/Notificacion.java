package com.luisbaquiax.electionsgt.modules.notifications.domain.models;

import java.time.Instant;

/**
 * El id es nulo hasta guardarla. Los cambios devuelven una copia.
 *
 * @param referenciaId  id de la cuenta, el partido, la candidatura o el empadronamiento
 * @param estadoTramite estado informado al destinatario
 * @param motivo        nulo si el trámite no lo lleva
 * @param ultimoError   nulo si no ha fallado o si ya se envió
 */
public record Notificacion(
        Long id,
        String destinatario,
        TipoNotificacion tramite,
        long referenciaId,
        String estadoTramite,
        String motivo,
        Contenido contenido,
        EstadoEnvio estado,
        int intentos,
        String ultimoError,
        Instant creadaEn,
        Instant enviadaEn) {

    public static Notificacion pendiente(
            String destinatario,
            TipoNotificacion tramite,
            long referenciaId,
            String estadoTramite,
            String motivo,
            Contenido contenido,
            Instant ahora) {

        return new Notificacion(
                null,
                destinatario,
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                contenido,
                EstadoEnvio.PENDIENTE,
                0,
                null,
                ahora,
                null);
    }

    public Notificacion enviada(Instant ahora) {
        return conResultado(EstadoEnvio.ENVIADA, null, ahora);
    }

    public Notificacion fallida(String error) {
        return conResultado(EstadoEnvio.FALLIDA, error, null);
    }

    private Notificacion conResultado(EstadoEnvio resultado, String error, Instant fechaEnvio) {
        return new Notificacion(
                id,
                destinatario,
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                contenido,
                resultado,
                intentos + 1,
                error,
                creadaEn,
                fechaEnvio);
    }

    /** Omite los datos personales para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "Notificacion[id=" + id + ", tramite=" + tramite + ", estado=" + estado + "]";
    }
}
