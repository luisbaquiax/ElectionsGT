package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ICorreoSender;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.ResultadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EnviarNotificacionUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-15T14:30:00Z");
    private static final Mensaje MENSAJE = new Mensaje("Asunto", "Cuerpo");

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final ICorreoSender correo = mock(ICorreoSender.class);
    private final EnviarNotificacionUseCase enviar = new EnviarNotificacionUseCase(
            notificaciones,
            correo,
            new RegistroEnvio(notificaciones, Clock.fixed(AHORA, ZoneOffset.UTC)));
    private final Notificacion pendiente = Notificacion.pendiente(
            "ana@example.com",
            TipoNotificacion.PARTIDO,
            5,
            "APROBADO",
            null,
            MENSAJE,
            AHORA);

    @Test
    void guardaElEnvioCorrecto() {
        existe(pendiente);
        when(correo.enviar("ana@example.com", MENSAJE)).thenReturn(ResultadoEnvio.correcto());

        enviar.ejecutar(40);

        Notificacion guardada = guardada();
        assertThat(guardada.estado()).isEqualTo(EstadoEnvio.ENVIADA);
        assertThat(guardada.intentos()).isEqualTo(1);
        assertThat(guardada.enviadaEn()).isEqualTo(AHORA);
    }

    @Test
    void guardaLaCausaDelFallo() {
        existe(pendiente);
        when(correo.enviar(any(), any())).thenReturn(ResultadoEnvio.fallido("Sin conexión."));

        enviar.ejecutar(40);

        Notificacion guardada = guardada();
        assertThat(guardada.estado()).isEqualTo(EstadoEnvio.FALLIDA);
        assertThat(guardada.ultimoError()).isEqualTo("Sin conexión.");
        assertThat(guardada.enviadaEn()).isNull();
    }

    @Test
    void unReintentoCorrectoSumaElIntentoYBorraElError() {
        existe(new Notificacion(
                40L,
                "ana@example.com",
                TipoNotificacion.PARTIDO,
                5,
                "APROBADO",
                null,
                MENSAJE,
                EstadoEnvio.PENDIENTE,
                1,
                "Sin conexión.",
                AHORA,
                null));
        when(correo.enviar(any(), any())).thenReturn(ResultadoEnvio.correcto());

        enviar.ejecutar(40);

        assertThat(guardada().intentos()).isEqualTo(2);
        assertThat(guardada().ultimoError()).isNull();
    }

    @Test
    void siLaColaEstaLlenaQuedaFallidaSinEnviarse() {
        existe(pendiente);

        enviar.descartar(40);

        assertThat(guardada().estado()).isEqualTo(EstadoEnvio.FALLIDA);
        verifyNoInteractions(correo);
    }

    @Test
    void noRepiteUnaQueYaSeEnvio() {
        existe(pendiente.enviada(AHORA));

        enviar.ejecutar(40);

        verifyNoInteractions(correo);
        verify(notificaciones, never()).guardar(any());
    }

    private void existe(Notificacion notificacion) {
        when(notificaciones.buscar(40)).thenReturn(Optional.of(notificacion));
    }

    private Notificacion guardada() {
        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones).guardar(guardada.capture());
        return guardada.getValue();
    }
}
