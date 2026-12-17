package com.luisbaquiax.electionsgt.modules.notifications.application.usecase.registrar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.application.usecase.enviar.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.IUsuarioLookup;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegistrarNotificacionUseCaseTest {

    /** Las 08:30 del 15 de enero en Guatemala. */
    private static final Instant FECHA = Instant.parse("2027-01-15T14:30:00Z");
    private static final Instant AHORA = FECHA.plusSeconds(1);
    private static final Cui CUI = new Cui("1000000000101");

    private final IUsuarioLookup usuarios = mock(IUsuarioLookup.class);
    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);
    private final RegistrarNotificacionUseCase registrar = new RegistrarNotificacionUseCase(
            usuarios, notificaciones, eventos, Clock.fixed(AHORA, ZoneOffset.UTC));

    @BeforeEach
    void preparar() {
        when(usuarios.buscarPorCui(CUI))
                .thenReturn(Optional.of(new UsuarioResumen(7L, "ana@example.com")));
        when(notificaciones.guardar(any())).thenAnswer(llamada -> {
            Notificacion nueva = llamada.getArgument(0);
            return new Notificacion(
                    40L,
                    nueva.destinatario(),
                    nueva.tramite(),
                    nueva.referenciaId(),
                    nueva.estadoTramite(),
                    nueva.motivo(),
                    nueva.mensaje(),
                    nueva.estado(),
                    nueva.intentos(),
                    nueva.ultimoError(),
                    nueva.creadaEn(),
                    nueva.enviadaEn());
        });
    }

    @Test
    void unaObservacionIndicaElMotivoYQueDebeCorregirse() {
        registrar.ejecutar(solicitud(
                TipoTramite.PARTIDO, EstadoSolicitud.OBSERVADO, "Logotipo ilegible"));

        Notificacion guardada = guardada();
        assertThat(guardada).isEqualTo(Notificacion.pendiente(
                "ana@example.com",
                TipoNotificacion.PARTIDO,
                5,
                "OBSERVADO",
                "Logotipo ilegible",
                guardada.mensaje(),
                AHORA));
        assertThat(guardada.mensaje().asunto()).isEqualTo("Solicitud de partido: OBSERVADO");
        assertThat(guardada.mensaje().cuerpo()).isEqualTo("""
                Trámite: inscripción de partido
                Nombre: Alianza
                Estado: OBSERVADO
                Motivo: Logotipo ilegible
                Fecha: 15/01/2027 08:30 (hora de Guatemala)

                Corrija y reenvíe la solicitud antes de que venza el plazo.

                ElectionsGT es una simulación académica.
                """);
        verify(eventos).publishEvent(new NotificacionRegistrada(40));
    }

    @Test
    void unaAprobacionSinMotivoNoLoMenciona() {
        for (String motivo : new String[]{null, " "})
            registrar.ejecutar(solicitud(
                    TipoTramite.CANDIDATURA, EstadoSolicitud.APROBADO, motivo));

        ArgumentCaptor<Notificacion> guardadas = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones, times(2)).guardar(guardadas.capture());
        assertThat(guardadas.getAllValues()).allSatisfy(guardada -> {
            assertThat(guardada.tramite()).isEqualTo(TipoNotificacion.CANDIDATURA);
            assertThat(guardada.mensaje().cuerpo())
                    .contains("inscripción de candidatura", "Estado: APROBADO")
                    .doesNotContain("Motivo", "Corrija");
        });
    }

    @Test
    void elEmpadronamientoIndicaCentroYMesa() {
        registrar.ejecutar(new CiudadanoEmpadronado(
                30, "Elección 2027", CUI, "Escuela Central", "Zona 1", "M-2", FECHA));

        Notificacion guardada = guardada();
        assertThat(guardada.tramite()).isEqualTo(TipoNotificacion.EMPADRONAMIENTO);
        assertThat(guardada.estadoTramite()).isEqualTo("REGISTRADO");
        assertThat(guardada.mensaje().cuerpo()).contains(
                "Elección: Elección 2027",
                "Centro: Escuela Central",
                "Dirección: Zona 1",
                "Mesa: M-2");
    }

    @Test
    void sinCuentaNoRegistraNiFalla() {
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.empty());

        registrar.ejecutar(solicitud(TipoTramite.PARTIDO, EstadoSolicitud.APROBADO, null));

        verifyNoInteractions(notificaciones, eventos);
    }

    private Notificacion guardada() {
        ArgumentCaptor<Notificacion> guardada = ArgumentCaptor.forClass(Notificacion.class);
        verify(notificaciones).guardar(guardada.capture());
        return guardada.getValue();
    }

    private static SolicitudRevisada solicitud(
            TipoTramite tramite,
            EstadoSolicitud estado,
            String motivo) {

        return new SolicitudRevisada(tramite, 5, "Alianza", CUI, estado, motivo, FECHA);
    }
}
