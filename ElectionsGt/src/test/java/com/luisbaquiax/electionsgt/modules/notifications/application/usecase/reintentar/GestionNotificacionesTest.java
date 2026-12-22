package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.reintentar;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.consultar.ConsultarNotificaciones;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.recuperar.RecuperarPendientesUseCase;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GestionNotificacionesTest {

    private static final Instant AHORA = Instant.parse("2027-01-15T14:30:00Z");

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
    private final ReintentarNotificacionUseCase reintentar =
            new ReintentarNotificacionUseCase(notificaciones, eventos);
    private final Notificacion notificacion = Notificacion.pendiente(
            "ana@example.com",
            TipoNotificacion.PARTIDO,
            5,
            "APROBADO",
            null,
            new Contenido("Asunto", Map.of()),
            AHORA);

    @Test
    void reintentaUnaFallida() {
        when(notificaciones.volverAPendiente(40)).thenReturn(true);
        when(notificaciones.buscar(40)).thenReturn(Optional.of(notificacion));

        assertThat(reintentar.ejecutar(40)).isEqualTo(notificacion);
        verify(eventos).publishEvent(new NotificacionRegistrada(40));
    }

    @Test
    void rechazaUnaInexistenteOQueNoEstaFallida() {
        falla("notificacion-no-encontrada");

        when(notificaciones.buscar(40)).thenReturn(Optional.of(notificacion));
        falla("notificacion-no-reintentable");
        verifyNoInteractions(eventos);
    }

    @Test
    void alArrancarDejaFallidasLasInterrumpidas() {
        when(notificaciones.marcarPendientesComoFallidas(any())).thenReturn(2, 0);
        RecuperarPendientesUseCase recuperar = new RecuperarPendientesUseCase(notificaciones);

        recuperar.ejecutar();
        recuperar.ejecutar();

        verify(notificaciones, times(2)).marcarPendientesComoFallidas(
                "El envío se interrumpió al detenerse la aplicación.");
    }

    @Test
    void listaPorEstado() {
        SolicitudPagina solicitud = new SolicitudPagina(0, 20);
        Pagina<Notificacion> pagina = new Pagina<>(List.of(notificacion), 0, 20, 1);
        when(notificaciones.listar(EstadoEnvio.PENDIENTE, solicitud)).thenReturn(pagina);

        assertThat(new ConsultarNotificaciones(notificaciones)
                .listar(EstadoEnvio.PENDIENTE, solicitud)).isEqualTo(pagina);
    }

    private void falla(String codigo) {
        assertThatThrownBy(() -> reintentar.ejecutar(40)).isInstanceOfSatisfying(
                ElectionsException.class,
                error -> assertThat(error.getCode()).isEqualTo(codigo));
    }
}
