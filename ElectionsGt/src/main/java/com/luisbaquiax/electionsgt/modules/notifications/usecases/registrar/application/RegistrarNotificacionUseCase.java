package com.luisbaquiax.electionsgt.modules.notifications.usecases.registrar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.electionsgt.modules.users.application.api.IUsuarioLookup;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

/**
 * Guarda la notificación y pide su envío al confirmarse la transacción.
 *
 * <p>Las obligatorias (revisiones y empadronamiento) exigen la transacción del trámite. Las
 * informativas abren la suya después, así que no pueden revertirlo.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrarNotificacionUseCase {

    private static final String REGISTRADO = "REGISTRADO";

    private final IUsuarioLookup usuarios;
    private final INotificacionRepository notificaciones;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(SolicitudRevisada solicitud) {
        registrar(
                solicitud.representante(),
                switch (solicitud.tramite()) {
                    case PARTIDO -> TipoNotificacion.PARTIDO;
                    case CANDIDATURA -> TipoNotificacion.CANDIDATURA;
                },
                solicitud.solicitudId(),
                solicitud.estado().name(),
                solicitud.motivo(),
                RedactorContenido.de(solicitud));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(CiudadanoEmpadronado empadronado) {
        registrar(
                empadronado.ciudadano(),
                TipoNotificacion.EMPADRONAMIENTO,
                empadronado.empadronamientoId(),
                REGISTRADO,
                null,
                RedactorContenido.de(empadronado));
    }

    @Transactional
    public void ejecutar(CuentaRegistrada cuenta) {
        guardar(
                cuenta.correo(),
                TipoNotificacion.CUENTA,
                cuenta.usuarioId(),
                REGISTRADO,
                null,
                RedactorContenido.de(cuenta));
    }

    @Transactional
    public void ejecutar(PartidoEnviado partido) {
        registrar(
                partido.representante(),
                TipoNotificacion.PARTIDO,
                partido.partidoId(),
                EstadoSolicitud.PENDIENTE.name(),
                null,
                RedactorContenido.de(partido));
    }

    @Transactional
    public void ejecutar(CandidaturaEnviada candidatura) {
        registrar(
                candidatura.representante(),
                TipoNotificacion.CANDIDATURA,
                candidatura.candidaturaId(),
                EstadoSolicitud.PENDIENTE.name(),
                null,
                RedactorContenido.de(candidatura));
    }

    private void registrar(
            Cui ciudadano,
            TipoNotificacion tramite,
            long referenciaId,
            String estadoTramite,
            String motivo,
            Contenido contenido) {

        Optional<UsuarioResumen> cuenta = usuarios.buscarPorCui(ciudadano);
        if (cuenta.isEmpty()) {
            log.warn("Sin cuenta que notificar: {} {}", tramite, referenciaId);
            return;
        }
        guardar(cuenta.get().correo(), tramite, referenciaId, estadoTramite, motivo, contenido);
    }

    private void guardar(
            String destinatario,
            TipoNotificacion tramite,
            long referenciaId,
            String estadoTramite,
            String motivo,
            Contenido contenido) {

        Notificacion notificacion = notificaciones.guardar(Notificacion.pendiente(
                destinatario,
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                contenido,
                reloj.instant()));
        eventos.publishEvent(new NotificacionRegistrada(notificacion.id()));
    }
}
