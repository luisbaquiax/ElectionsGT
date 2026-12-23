package com.luisbaquiax.electionsgt.modules.notifications.usecases.recuperar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Una notificación PENDIENTE al arrancar quedó interrumpida. Supone una sola instancia. */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecuperarPendientesUseCase {

    private final INotificacionRepository notificaciones;

    /** Las deja FALLIDA para que el administrador pueda reintentarlas. */
    @Transactional
    public void ejecutar() {
        int interrumpidas = notificaciones.marcarPendientesComoFallidas(
                "El envío se interrumpió al detenerse la aplicación.");
        if (interrumpidas > 0)
            log.warn("Notificaciones interrumpidas que se pueden reintentar: {}", interrumpidas);
    }
}
