package com.luisbaquiax.electionsgt.modules.notifications.usecases.reintentar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ElectionsException;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ReintentarNotificacionUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-15T14:30:00Z");
    private static final ReintentarNotificacionCommand COMMAND =
            new ReintentarNotificacionCommand(40);

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
    private final ReintentarNotificacionUseCase reintentar =
            new ReintentarNotificacionUseCase(notificaciones, eventos);
    private final Notificacion notificacion = new Notificacion(
            40L,
            "ana@example.com",
            TipoNotificacion.PARTIDO,
            5,
            "APROBADO",
            null,
            new Contenido("Asunto", Map.of()),
            EstadoEnvio.FALLIDA,
            1,
            "Sin conexión",
            AHORA,
            null);

    @Test
    void reintentaUnaFallida() {
        when(notificaciones.volverAPendiente(40)).thenReturn(true);
        when(notificaciones.buscar(40)).thenReturn(Optional.of(notificacion));

        ReintentarNotificacionResult result = reintentar.ejecutar(COMMAND);

        assertThat(result.destinatario()).isEqualTo("ana@example.com");
        assertThat(result.id()).isEqualTo(40);
        verify(eventos).publishEvent(new NotificacionRegistrada(40));
    }

    @Test
    void rechazaUnaInexistenteOQueNoEstaFallida() {
        falla("notificacion-no-encontrada");

        when(notificaciones.buscar(40)).thenReturn(Optional.of(notificacion));
        falla("notificacion-no-reintentable");
        verifyNoInteractions(eventos);
    }

    private void falla(String codigo) {
        assertThatThrownBy(() -> reintentar.ejecutar(COMMAND)).isInstanceOfSatisfying(
                ElectionsException.class,
                error -> assertThat(error.getCode()).isEqualTo(codigo));
    }
}
