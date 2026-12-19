package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.crear.CrearEleccionUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.usecase.modificar.ModificarEleccionUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GuardarEleccionUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");
    private static final DatosEleccionCommand DATOS = new DatosEleccionCommand(
            "E-1", "Nuevo nombre", DatosElectorales.calendario());
    private static final Eleccion EXISTENTE = new Eleccion(
            1L,
            "E-1",
            "Elección",
            DatosElectorales.calendario(),
            EstadoEleccion.CONFIGURACION,
            2,
            AHORA.minusSeconds(60),
            AHORA.minusSeconds(60));

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final Clock reloj = Clock.fixed(AHORA, ZoneOffset.UTC);
    private final CrearEleccionUseCase crear = new CrearEleccionUseCase(elecciones, reloj);

    @BeforeEach
    void devolverLoGuardado() {
        when(elecciones.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void creaConLaHoraDelReloj() {
        Eleccion creada = crear.ejecutar(DATOS);

        assertThat(creada.estado()).isEqualTo(EstadoEleccion.CONFIGURACION);
        assertThat(creada.creadaEn()).isEqualTo(AHORA);
    }

    @Test
    void distingueElCodigoRepetidoDeOtraEleccionEnCurso() {
        when(elecciones.existeSinPublicar()).thenReturn(true);
        noCrea("eleccion-en-curso");

        when(elecciones.buscar("E-1")).thenReturn(Optional.of(EXISTENTE));
        noCrea("eleccion-codigo-repetido");
    }

    @Test
    void modificaSinPerderLaFechaDeCreacion() {
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(EXISTENTE));

        Eleccion modificada = new ModificarEleccionUseCase(elecciones, reloj).ejecutar(DATOS, 2);

        assertThat(modificada.nombre()).isEqualTo("Nuevo nombre");
        assertThat(modificada.creadaEn()).isEqualTo(EXISTENTE.creadaEn());
        assertThat(modificada.actualizadaEn()).isEqualTo(AHORA);
    }

    private void noCrea(String codigo) {
        assertThatThrownBy(() -> crear.ejecutar(DATOS))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
        verify(elecciones, never()).guardar(any());
    }
}
