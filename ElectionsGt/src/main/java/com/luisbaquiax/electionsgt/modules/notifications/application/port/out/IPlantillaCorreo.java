package com.luisbaquiax.electionsgt.modules.notifications.application.port.out;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;

public interface IPlantillaCorreo {

    /** Llena la plantilla del trámite con los datos guardados. */
    Mensaje llenar(Notificacion notificacion);
}
