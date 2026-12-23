package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.registrar.application.RegistrarNotificacionUseCase;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Avisos informativos: se registran en otro hilo, después de confirmar la operación, para no
 * revertirla ni ocupar una segunda conexión. Si el registro falla, el aviso se pierde.
 */
@Slf4j
@Component
class AvisosListener {

    private final RegistrarNotificacionUseCase registrarNotificacion;
    private final TaskExecutor ejecutor;

    AvisosListener(
            RegistrarNotificacionUseCase registrarNotificacion,
            @Qualifier("ejecutorNotificaciones") TaskExecutor ejecutor) {

        this.registrarNotificacion = registrarNotificacion;
        this.ejecutor = ejecutor;
    }

    /** El registro de cuentas no abre transacción; sin fallback, el evento se ignoraría. */
    @TransactionalEventListener(fallbackExecution = true)
    void alRegistrar(CuentaRegistrada evento) {
        registrarAparte(evento, () -> registrarNotificacion.ejecutar(evento));
    }

    @TransactionalEventListener
    void alEnviar(PartidoEnviado evento) {
        registrarAparte(evento, () -> registrarNotificacion.ejecutar(evento));
    }

    @TransactionalEventListener
    void alEnviar(CandidaturaEnviada evento) {
        registrarAparte(evento, () -> registrarNotificacion.ejecutar(evento));
    }

    private void registrarAparte(Object evento, Runnable registro) {
        try {
            ejecutor.execute(() -> intentar(evento, registro));
        } catch (TaskRejectedException _) {
            log.warn("Aviso descartado, hay demasiados envíos en espera: {}", evento);
        }
    }

    /** Solo escribe el tipo del error: su texto puede incluir datos personales. */
    private static void intentar(Object evento, Runnable registro) {
        try {
            registro.run();
        } catch (RuntimeException ex) {
            log.warn("No se pudo registrar el aviso {}: {}",
                    evento, ex.getClass().getSimpleName());
        }
    }
}
