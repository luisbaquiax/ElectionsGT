package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.modules.notifications.usecases.recuperar.application.RecuperarPendientesUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

/** Se ejecuta antes de aceptar peticiones, así que no toca envíos nuevos. */
@Component
@RequiredArgsConstructor
class RecuperacionAlArrancar implements SmartInitializingSingleton {

    private final RecuperarPendientesUseCase recuperarPendientes;

    @Override
    public void afterSingletonsInstantiated() {
        recuperarPendientes.ejecutar();
    }
}
