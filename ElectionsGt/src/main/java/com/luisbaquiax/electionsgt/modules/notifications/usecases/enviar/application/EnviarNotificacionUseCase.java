package com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.IPlantillaCorreo;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Se ejecuta sin transacción para no retener una conexión mientras responde el servidor. */
@Slf4j
@Service
@RequiredArgsConstructor
public class EnviarNotificacionUseCase {

    private final INotificacionRepository notificaciones;
    private final IPlantillaCorreo plantillas;
    private final ICorreoSender correo;
    private final RegistroEnvio registro;

    // Sin @Transactional a propósito: envía por SMTP; el resultado se guarda en RegistroEnvio.
    public void ejecutar(long id) {
        pendiente(id).ifPresent(notificacion ->
                registro.guardar(notificacion, enviar(notificacion)));
    }

    /** Una plantilla con errores también queda registrada, para reintentar al corregirla. */
    private ResultadoEnvio enviar(Notificacion notificacion) {
        Mensaje mensaje;
        try {
            mensaje = plantillas.llenar(notificacion);
        } catch (RuntimeException ex) {
            log.error("Plantilla inválida en la notificación {}: {}",
                    notificacion.id(), ex.getMessage());
            return ResultadoEnvio.fallido("No se pudo generar el contenido del correo.");
        }
        return correo.enviar(notificacion.destinatario(), mensaje);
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
