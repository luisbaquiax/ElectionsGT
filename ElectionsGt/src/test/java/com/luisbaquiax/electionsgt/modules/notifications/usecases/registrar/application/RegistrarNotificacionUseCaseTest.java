package com.luisbaquiax.electionsgt.modules.notifications.usecases.registrar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.usecases.enviar.application.NotificacionRegistrada;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.api.events.CuentaRegistrada;
import com.luisbaquiax.electionsgt.modules.users.application.api.IUsuarioLookup;
import com.luisbaquiax.electionsgt.modules.users.application.api.UsuarioResumen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RegistrarNotificacionUseCaseTest {

    /** Las 08:30 del 15 de enero en Guatemala. */
    private static final Instant FECHA = Instant.parse("2027-01-15T14:30:00Z");
    private static final String FECHA_LOCAL = "15/01/2027 08:30 (hora de Guatemala)";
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
                    nueva.contenido(),
                    nueva.estado(),
                    nueva.intentos(),
                    nueva.ultimoError(),
                    nueva.creadaEn(),
                    nueva.enviadaEn());
        });
    }

    @Test
    void unaObservacionGuardaElMotivoYLosDatosDeLaPlantilla() {
        registrar.ejecutar(solicitud(
                TipoTramite.PARTIDO, EstadoSolicitud.OBSERVADO, "Logotipo ilegible"));

        comprueba(
                TipoNotificacion.PARTIDO,
                5,
                "OBSERVADO",
                "Logotipo ilegible",
                new Contenido("Solicitud de partido: OBSERVADO", Map.of(
                        "tramite", "partido",
                        "nombre", "Alianza",
                        "fecha", FECHA_LOCAL)));
        verify(eventos).publishEvent(new NotificacionRegistrada(40));
    }

    @Test
    void elEmpadronamientoIndicaCentroYMesa() {
        registrar.ejecutar(new CiudadanoEmpadronado(
                30, "Elección 2027", CUI, "Escuela Central", "Zona 1", "M-2", FECHA));

        comprueba(
                TipoNotificacion.EMPADRONAMIENTO,
                30,
                "REGISTRADO",
                null,
                new Contenido("Empadronamiento confirmado", Map.of(
                        "eleccion", "Elección 2027",
                        "centro", "Escuela Central",
                        "direccion", "Zona 1",
                        "mesa", "M-2",
                        "fecha", FECHA_LOCAL)));
    }

    @Test
    void laCuentaNuevaUsaElCorreoDelEvento() {
        registrar.ejecutar(new CuentaRegistrada(7, "ana@example.com", FECHA));

        comprueba(
                TipoNotificacion.CUENTA,
                7,
                "REGISTRADO",
                null,
                new Contenido("Cuenta registrada", Map.of("fecha", FECHA_LOCAL)));
        verifyNoInteractions(usuarios);
    }

    @Test
    void unPartidoNuevoQuedaPendiente() {
        registrar.ejecutar(new PartidoEnviado(5, "Alianza", "ALI", CUI, null, FECHA));

        comprueba(
                TipoNotificacion.PARTIDO,
                5,
                "PENDIENTE",
                null,
                new Contenido("Solicitud de partido recibida", Map.of(
                        "tramite", "partido",
                        "nombre", "Alianza",
                        "siglas", "ALI",
                        "fecha", FECHA_LOCAL)));
    }

    @Test
    void unaCandidaturaCorregidaIndicaElEstadoAnterior() {
        registrar.ejecutar(new CandidaturaEnviada(
                9, "Ana", Cargo.ALCALDIA, "0101", CUI, EstadoSolicitud.OBSERVADO, FECHA));

        comprueba(
                TipoNotificacion.CANDIDATURA,
                9,
                "PENDIENTE",
                null,
                new Contenido("Corrección de candidatura recibida", Map.of(
                        "tramite", "candidatura",
                        "nombre", "Ana",
                        "cargo", "Alcaldía",
                        "municipio", "0101",
                        "anterior", "OBSERVADO",
                        "fecha", FECHA_LOCAL)));
    }

    @Test
    void unaCandidaturaPresidencialNoTieneMunicipio() {
        registrar.ejecutar(new CandidaturaEnviada(
                9, "Ana", Cargo.PRESIDENCIA, null, CUI, null, FECHA));

        assertThat(guardada().contenido().datos())
                .containsEntry("cargo", "Presidencia")
                .doesNotContainKeys("municipio", "anterior");
    }

    @Test
    void sinCuentaNoRegistraNiFalla() {
        when(usuarios.buscarPorCui(CUI)).thenReturn(Optional.empty());

        registrar.ejecutar(solicitud(TipoTramite.PARTIDO, EstadoSolicitud.APROBADO, null));

        verifyNoInteractions(notificaciones, eventos);
    }

    private void comprueba(
            TipoNotificacion tramite,
            long referenciaId,
            String estado,
            String motivo,
            Contenido contenido) {

        assertThat(guardada()).isEqualTo(Notificacion.pendiente(
                "ana@example.com",
                tramite,
                referenciaId,
                estado,
                motivo,
                contenido,
                AHORA));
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
