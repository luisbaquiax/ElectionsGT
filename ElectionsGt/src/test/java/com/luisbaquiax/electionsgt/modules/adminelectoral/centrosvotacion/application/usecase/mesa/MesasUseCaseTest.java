package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.crear.CrearMesaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.eliminar.EliminarMesaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.mesa.modificar.ModificarMesaUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Mesa;
import com.luisbaquiax.electionsgt.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MesasUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");

    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);
    private final UbicacionMesas ubicacion = new UbicacionMesas(elecciones, centros);

    @BeforeEach
    void preparar() {
        eleccionEn(EstadoEleccion.CONFIGURACION);
        when(centros.buscar(1, "C-1")).thenReturn(Optional.of(new Centro(
                5L, 1, "C-1", "Centro", "Parque", "01", "0101", AHORA)));
        when(mesas.buscar(5, "M-1")).thenReturn(Optional.of(new Mesa(8L, 5, "M-1", 10, 0)));
        when(mesas.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
    }

    @Test
    void creaUnaMesaVaciaEnElCentro() {
        Mesa mesa = new CrearMesaUseCase(ubicacion, mesas).ejecutar("E-1", "C-1", "M-2", 20);

        assertThat(mesa).isEqualTo(new Mesa(null, 5, "M-2", 20, 0));
        assertThat(mesa.disponibles()).isEqualTo(20);
    }

    @Test
    void modificaLaCapacidadYElimina() {
        Mesa mesa = new ModificarMesaUseCase(ubicacion, mesas).ejecutar("E-1", "C-1", "M-1", 30);
        assertThat(mesa).isEqualTo(new Mesa(8L, 5, "M-1", 30, 0));

        new EliminarMesaUseCase(ubicacion, mesas).ejecutar("E-1", "C-1", "M-1");
        verify(mesas).eliminar(8);
    }

    @Test
    void noCambiaLasMesasFueraDeConfiguracion() {
        eleccionEn(EstadoEleccion.PROGRAMADA);

        assertThatThrownBy(() -> new EliminarMesaUseCase(ubicacion, mesas)
                .ejecutar("E-1", "C-1", "M-1"))
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("eleccion-estado-no-permitido"));
        verify(mesas, never()).eliminar(anyLong());
    }

    @Test
    void distingueQueRecursoNoExiste() {
        EliminarMesaUseCase eliminar = new EliminarMesaUseCase(ubicacion, mesas);

        noExiste("eleccion-no-encontrada", () -> eliminar.ejecutar("X", "C-1", "M-1"));
        noExiste("centro-no-encontrado", () -> eliminar.ejecutar("E-1", "X", "M-1"));
        noExiste("mesa-no-encontrada", () -> eliminar.ejecutar("E-1", "C-1", "X"));
    }

    private static void noExiste(String codigo, Runnable operacion) {
        assertThatThrownBy(operacion::run)
                .isInstanceOfSatisfying(NotFoundException.class, error ->
                        assertThat(error.getCode()).isEqualTo(codigo));
    }

    private void eleccionEn(EstadoEleccion estado) {
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L, "E-1", "Elección", DatosElectorales.calendario(), estado, 0, AHORA, AHORA)));
    }
}
