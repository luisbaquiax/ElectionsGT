package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.registrar.application.RegistrarNotificacionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Si el trámite se revierte, no se llama. Si no se puede guardar, se revierte el trámite. */
@Component
@RequiredArgsConstructor
class TramitesListener {

    private final RegistrarNotificacionUseCase registrarNotificacion;

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void alRevisar(SolicitudRevisada evento) {
        registrarNotificacion.ejecutar(evento);
    }

    @TransactionalEventListener(phase = TransactionPhase.BEFORE_COMMIT)
    void alEmpadronar(CiudadanoEmpadronado evento) {
        registrarNotificacion.ejecutar(evento);
    }
}
