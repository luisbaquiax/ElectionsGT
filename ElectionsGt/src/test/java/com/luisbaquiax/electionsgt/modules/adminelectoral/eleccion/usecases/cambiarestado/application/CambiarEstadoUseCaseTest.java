package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CambiarEstadoUseCaseTest {

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final ICandidaturaConsulta candidaturas = mock(ICandidaturaConsulta.class);
    private final ApplicationEventPublisher eventos = mock(ApplicationEventPublisher.class);

    @BeforeEach
    void eleccionCompleta() {
        when(elecciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(candidaturas.hayPresidencialAprobada(1)).thenReturn(true);
        when(candidaturas.municipiosConAlcaldiaAprobada(1)).thenReturn(Set.of("0101", "0901"));
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101", "0901"));
        when(centros.codigosSinMesas(1)).thenReturn(List.of());
    }

    @Test
    void programaUnaEleccionCompletaSinPublicarEventos() {
        assertThat(programar().estado()).isEqualTo(EstadoEleccion.PROGRAMADA);
        verify(eventos, never()).publishEvent(any(Object.class));
    }

    @Test
    void exigeUnaCandidaturaPresidencial() {
        when(candidaturas.hayPresidencialAprobada(1)).thenReturn(false);
        faltaParaProgramar("presidencial");
    }

    @Test
    void exigeCentros() {
        when(centros.municipiosConCentros(1)).thenReturn(Set.of());
        faltaParaProgramar("al menos un centro");
    }

    @Test
    void exigeMesasEnCadaCentro() {
        when(centros.codigosSinMesas(1)).thenReturn(List.of("C-7"));
        faltaParaProgramar("C-7");
    }

    @Test
    void exigeAlcaldiaEnCadaMunicipioConCentros() {
        when(candidaturas.municipiosConAlcaldiaAprobada(1)).thenReturn(Set.of("0101"));
        faltaParaProgramar("0901");
    }

    @Test
    void publicaElCierreParaElEscrutinio() {
        ejecutar(EstadoEleccion.ABIERTA, EstadoEleccion.CERRADA, DatosElectorales.CIERRE);

        verify(eventos).publishEvent(
                (Object) new EleccionCerrada(1, "E-1", DatosElectorales.CIERRE));
    }

    @Test
    void noOfrecePublicar() {
        assertThatThrownBy(() -> ejecutar(
                EstadoEleccion.CERRADA,
                EstadoEleccion.PUBLICADA,
                DatosElectorales.CIERRE))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("transicion-no-permitida"));
        verify(elecciones, never()).guardar(any());
    }

    private void faltaParaProgramar(String texto) {
        assertThatThrownBy(this::programar)
                .hasMessageContaining(texto)
                .isInstanceOfSatisfying(BusinessRuleException.class, error ->
                        assertThat(error.getCode()).isEqualTo("eleccion-incompleta"));
        verify(elecciones, never()).guardar(any());
    }

    private CambiarEstadoResult programar() {
        return ejecutar(
                EstadoEleccion.CONFIGURACION,
                EstadoEleccion.PROGRAMADA,
                DatosElectorales.LIMITE_CANDIDATURAS.plusSeconds(1));
    }

    private CambiarEstadoResult ejecutar(
            EstadoEleccion origen,
            EstadoEleccion destino,
            Instant ahora) {

        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), origen, 0, ahora, ahora)));
        return new CambiarEstadoUseCase(
                elecciones,
                new CambiarEstadoValidator(centros, candidaturas),
                eventos,
                Clock.fixed(ahora, ZoneOffset.UTC))
                .ejecutar(new CambiarEstadoCommand("E-1", destino));
    }
}
