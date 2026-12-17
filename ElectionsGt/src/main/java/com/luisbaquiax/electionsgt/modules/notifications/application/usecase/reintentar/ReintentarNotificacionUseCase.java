package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.reintentar;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReintentarNotificacionUseCase {

    private final INotificacionRepository notificaciones;
    private final ApplicationEventPublisher eventos;

    /** El cambio de estado es atómico: dos reintentos simultáneos envían un solo correo. */
    @Transactional
    public Notificacion ejecutar(long id) {
        boolean reintentable = notificaciones.volverAPendiente(id);
        Notificacion notificacion = notificaciones.buscar(id)
                .orElseThrow(() -> new NotFoundException(
                        "notificacion-no-encontrada",
                        "La notificación no existe."));
        if (!reintentable)
            throw new ConflictException(
                    "notificacion-no-reintentable",
                    "Solo se puede reintentar una notificación FALLIDA.");
        eventos.publishEvent(new NotificacionRegistrada(id));
        return notificacion;
    }
}
