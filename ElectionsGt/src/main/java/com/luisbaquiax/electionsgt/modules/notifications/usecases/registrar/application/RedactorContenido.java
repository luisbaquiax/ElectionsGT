package com.luisbaquiax.electionsgt.modules.notifications.usecases.registrar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/** Asunto y datos de cada plantilla. Nunca mencionan preferencias de voto. */
final class RedactorContenido {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private RedactorContenido() {
    }

    static Contenido de(CuentaRegistrada cuenta) {
        return new Contenido(
                "Cuenta registrada",
                Map.of("fecha", fecha(cuenta.registradaEn())));
    }

    static Contenido de(PartidoEnviado partido) {
        Map<String, String> datos = envio(
                "partido", partido.nombre(), partido.anterior(), partido.enviadoEn());
        datos.put("siglas", partido.siglas());
        return new Contenido(asuntoEnvio("partido", partido.anterior()), datos);
    }

    static Contenido de(CandidaturaEnviada candidatura) {
        Map<String, String> datos = envio(
                "candidatura",
                candidatura.nombre(),
                candidatura.anterior(),
                candidatura.enviadaEn());
        datos.put("cargo", candidatura.cargo() == Cargo.PRESIDENCIA
                ? "Presidencia"
                : "Alcaldía");
        if (candidatura.municipio() != null)
            datos.put("municipio", candidatura.municipio());
        return new Contenido(asuntoEnvio("candidatura", candidatura.anterior()), datos);
    }

    static Contenido de(SolicitudRevisada solicitud) {
        String tramite = solicitud.tramite() == TipoTramite.PARTIDO ? "partido" : "candidatura";
        return new Contenido(
                "Solicitud de " + tramite + ": " + solicitud.estado(),
                Map.of(
                        "tramite", tramite,
                        "nombre", solicitud.nombre(),
                        "fecha", fecha(solicitud.revisadaEn())));
    }

    static Contenido de(CiudadanoEmpadronado empadronado) {
        return new Contenido(
                "Empadronamiento confirmado",
                Map.of(
                        "eleccion", empadronado.eleccion(),
                        "centro", empadronado.centro(),
                        "direccion", empadronado.direccion(),
                        "mesa", empadronado.mesa(),
                        "fecha", fecha(empadronado.registradoEn())));
    }

    /** {@code anterior} solo existe en una corrección. */
    private static Map<String, String> envio(
            String tramite,
            String nombre,
            EstadoSolicitud anterior,
            Instant enviadaEn) {

        Map<String, String> datos = new HashMap<>();
        datos.put("tramite", tramite);
        datos.put("nombre", nombre);
        datos.put("fecha", fecha(enviadaEn));
        if (anterior != null)
            datos.put("anterior", anterior.name());
        return datos;
    }

    private static String asuntoEnvio(String tramite, EstadoSolicitud anterior) {
        return (anterior == null ? "Solicitud" : "Corrección") + " de " + tramite + " recibida";
    }

    private static String fecha(Instant instante) {
        return FECHA.format(HoraGuatemala.desde(instante)) + " (hora de Guatemala)";
    }
}
