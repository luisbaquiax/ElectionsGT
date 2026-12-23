package com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.domain.exceptions.NotificationNotFoundException;
import com.luisbaquiax.electionsgt.modules.notifications.domain.exceptions.NotificationNotRetryableException;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.NotificacionRegistrada;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Vuelve a poner en cola una notificación FALLIDA. */
@Service
@RequiredArgsConstructor
public class ReintentarNotificacionUseCase {

    private final INotificacionRepository notificaciones;
    private final ApplicationEventPublisher eventos;

    /** El cambio de estado es atómico: dos reintentos simultáneos envían un solo correo. */
    @Transactional
    public ReintentarNotificacionResult ejecutar(ReintentarNotificacionCommand command) {
        boolean reintentable = notificaciones.volverAPendiente(command.id());
        Notificacion notificacion = notificaciones.buscar(command.id())
                .orElseThrow(NotificationNotFoundException::new);
        if (!reintentable)
            throw new NotificationNotRetryableException();
        eventos.publishEvent(new NotificacionRegistrada(command.id()));
        return ReintentarNotificacionResult.desde(notificacion);
    }
}
