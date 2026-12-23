package com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** Guarda el resultado en una transacción propia, separada del trámite y del envío. */
@Slf4j
@Component
@RequiredArgsConstructor
class RegistroEnvio {

    private final INotificacionRepository notificaciones;
    private final Clock reloj;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void guardar(Notificacion notificacion, ResultadoEnvio resultado) {
        notificaciones.guardar(resultado.esCorrecto()
                ? notificacion.enviada(reloj.instant())
                : notificacion.fallida(resultado.error()));
        if (!resultado.esCorrecto())
            log.warn("Falló el envío de la notificación {}: {}",
                    notificacion.id(), resultado.error());
    }
}
