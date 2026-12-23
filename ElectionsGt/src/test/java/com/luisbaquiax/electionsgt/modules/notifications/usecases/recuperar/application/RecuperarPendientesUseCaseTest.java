package com.luisbaquiax.electionsgt.modules.notifications.usecases.recuperar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RecuperarPendientesUseCaseTest {

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);

    @Test
    void alArrancarDejaFallidasLasInterrumpidas() {
        when(notificaciones.marcarPendientesComoFallidas(any())).thenReturn(2, 0);
        RecuperarPendientesUseCase recuperar = new RecuperarPendientesUseCase(notificaciones);

        recuperar.ejecutar();
        recuperar.ejecutar();

        verify(notificaciones, times(2)).marcarPendientesComoFallidas(
                "El envío se interrumpió al detenerse la aplicación.");
    }
}
