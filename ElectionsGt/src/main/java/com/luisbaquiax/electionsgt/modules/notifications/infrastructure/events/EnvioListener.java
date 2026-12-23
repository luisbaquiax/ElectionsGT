package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.EnviarNotificacionUseCase;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.NotificacionRegistrada;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Envía en otro hilo: un fallo del correo no afecta al trámite ni a su respuesta. */
@Component
class EnvioListener {

    private final EnviarNotificacionUseCase enviarNotificacion;
    private final TaskExecutor ejecutor;

    EnvioListener(
            EnviarNotificacionUseCase enviarNotificacion,
            @Qualifier("ejecutorNotificaciones") TaskExecutor ejecutor) {

        this.enviarNotificacion = enviarNotificacion;
        this.ejecutor = ejecutor;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void alConfirmar(NotificacionRegistrada evento) {
        try {
            ejecutor.execute(() -> enviarNotificacion.ejecutar(evento.id()));
        } catch (TaskRejectedException ex) {
            enviarNotificacion.descartar(evento.id());
        }
    }
}
