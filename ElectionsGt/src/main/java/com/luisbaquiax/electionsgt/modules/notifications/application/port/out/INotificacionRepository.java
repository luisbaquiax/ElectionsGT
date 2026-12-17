package com.luisbaquiax.electionsgt.modules.notifications.application.port.out;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface INotificacionRepository {

    Optional<Notificacion> buscar(long id);

    /** Las más recientes primero. Un estado nulo no filtra. */
    Pagina<Notificacion> listar(EstadoEnvio estado, SolicitudPagina solicitud);

    Notificacion guardar(Notificacion notificacion);

    /** Solo cambia una FALLIDA; devuelve {@code false} si no lo estaba o no existe. */
    boolean volverAPendiente(long id);

    /** Pasa todas las PENDIENTE a FALLIDA y devuelve cuántas eran. */
    int marcarPendientesComoFallidas(String error);
}
