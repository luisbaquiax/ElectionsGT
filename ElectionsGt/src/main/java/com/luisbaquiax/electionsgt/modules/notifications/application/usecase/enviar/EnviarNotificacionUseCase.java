package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Se ejecuta sin transacción para no retener una conexión mientras responde el servidor. */
@Service
@RequiredArgsConstructor
public class EnviarNotificacionUseCase {

    private final INotificacionRepository notificaciones;
    private final ICorreoSender correo;
    private final RegistroEnvio registro;

    public void ejecutar(long id) {
        pendiente(id).ifPresent(notificacion -> registro.guardar(
                notificacion,
                correo.enviar(notificacion.destinatario(), notificacion.mensaje())));
    }

    /** Registra como fallida una notificación que no se pudo poner en cola. */
    public void descartar(long id) {
        pendiente(id).ifPresent(notificacion -> registro.guardar(
                notificacion,
                ResultadoEnvio.fallido("Hay demasiados envíos en espera.")));
    }

    private Optional<Notificacion> pendiente(long id) {
        return notificaciones.buscar(id)
                .filter(notificacion -> notificacion.estado() == EstadoEnvio.PENDIENTE);
    }
}
