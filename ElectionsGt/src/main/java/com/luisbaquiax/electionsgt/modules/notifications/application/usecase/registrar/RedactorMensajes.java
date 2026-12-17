package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.registrar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.Instant;
import java.time.format.DateTimeFormatter;

/** Los mensajes nunca mencionan preferencias de voto. */
final class RedactorMensajes {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private RedactorMensajes() {
    }

    static Mensaje de(SolicitudRevisada solicitud) {
        boolean partido = solicitud.tramite() == TipoTramite.PARTIDO;
        StringBuilder cuerpo = new StringBuilder()
                .append("Trámite: inscripción de ")
                .append(partido ? "partido" : "candidatura")
                .append("\nNombre: ").append(solicitud.nombre())
                .append("\nEstado: ").append(solicitud.estado());
        if (solicitud.motivo() != null && !solicitud.motivo().isBlank())
            cuerpo.append("\nMotivo: ").append(solicitud.motivo());
        cuerpo.append("\nFecha: ").append(fecha(solicitud.revisadaEn()));
        if (solicitud.estado() == EstadoSolicitud.OBSERVADO)
            cuerpo.append("\n\nCorrija y reenvíe la solicitud antes de que venza el plazo.");
        return new Mensaje(
                "Solicitud de " + (partido ? "partido" : "candidatura")
                        + ": " + solicitud.estado(),
                cuerpo.append(pie()).toString());
    }

    static Mensaje de(CiudadanoEmpadronado empadronado) {
        return new Mensaje(
                "Empadronamiento confirmado",
                "Trámite: empadronamiento"
                        + "\nEstado: " + RegistrarNotificacionUseCase.REGISTRADO
                        + "\nElección: " + empadronado.eleccion()
                        + "\nCentro: " + empadronado.centro()
                        + "\nDirección: " + empadronado.direccion()
                        + "\nMesa: " + empadronado.mesa()
                        + "\nFecha: " + fecha(empadronado.registradoEn())
                        + pie());
    }

    private static String fecha(Instant instante) {
        return FECHA.format(HoraGuatemala.desde(instante)) + " (hora de Guatemala)";
    }

    private static String pie() {
        return "\n\nElectionsGT es una simulación académica.\n";
    }
}
