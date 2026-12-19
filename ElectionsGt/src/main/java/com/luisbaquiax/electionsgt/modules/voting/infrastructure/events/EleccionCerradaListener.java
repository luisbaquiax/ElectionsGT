package com.luisbaquiax.electionsgt.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.escrutinio.EscrutarEleccionUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Síncrono y en la transacción del cierre: si el escrutinio falla, la elección no se cierra. */
@Component
@RequiredArgsConstructor
class EleccionCerradaListener {

    private final EscrutarEleccionUseCase escrutarEleccion;

    @EventListener
    void alCerrar(EleccionCerrada evento) {
        escrutarEleccion.ejecutar(evento.eleccionId(), evento.cerradaEn());
    }
}
