package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.registrar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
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

/** Guarda la notificación en la transacción del trámite y pide su envío al confirmarse. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RegistrarNotificacionUseCase {

    static final String REGISTRADO = "REGISTRADO";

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
                RedactorMensajes.de(solicitud));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void ejecutar(CiudadanoEmpadronado empadronado) {
        registrar(
                empadronado.ciudadano(),
                TipoNotificacion.EMPADRONAMIENTO,
                empadronado.empadronamientoId(),
                REGISTRADO,
                null,
                RedactorMensajes.de(empadronado));
    }

    private void registrar(
            Cui ciudadano,
            TipoNotificacion tramite,
            long referenciaId,
            String estadoTramite,
            String motivo,
            Mensaje mensaje) {

        Optional<UsuarioResumen> cuenta = usuarios.buscarPorCui(ciudadano);
        if (cuenta.isEmpty()) {
            log.warn("Sin cuenta que notificar: {} {}", tramite, referenciaId);
            return;
        }
        Notificacion notificacion = notificaciones.guardar(Notificacion.pendiente(
                cuenta.get().correo(),
                tramite,
                referenciaId,
                estadoTramite,
                motivo,
                mensaje,
                reloj.instant()));
        eventos.publishEvent(new NotificacionRegistrada(notificacion.id()));
    }
}
