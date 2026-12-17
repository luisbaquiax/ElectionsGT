package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarNotificaciones {

    private final INotificacionRepository notificaciones;

    @Transactional(readOnly = true)
    public Pagina<Notificacion> listar(EstadoEnvio estado, SolicitudPagina solicitud) {
        return notificaciones.listar(estado, solicitud);
    }
}
