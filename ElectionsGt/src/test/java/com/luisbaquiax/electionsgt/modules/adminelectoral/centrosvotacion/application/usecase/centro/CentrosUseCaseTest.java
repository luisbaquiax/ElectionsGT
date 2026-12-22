package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.crear.CrearCentroUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.eliminar.EliminarCentroUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro.modificar.ModificarCentroUseCase;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaConsulta;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.electionsgt.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CentrosUseCaseTest {

    private static final Instant AHORA = Instant.parse("2027-01-01T06:00:00Z");
    private static final Centro CENTRO = new Centro(
            5L, 1, "C-1", "Centro", "Parque", "01", "0101", AHORA);

    private final ITerritorioLookup territorios = mock(ITerritorioLookup.class);
    private final IEleccionRepository elecciones = mock(IEleccionRepository.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final ICandidaturaConsulta candidaturas = mock(ICandidaturaConsulta.class);
    private final TransactionTemplate transaccion =
            new TransactionTemplate(mock(PlatformTransactionManager.class));
    private final ValidadorMunicipio validador = new ValidadorMunicipio(territorios);
    private final ProteccionMunicipio proteccion = new ProteccionMunicipio(centros, candidaturas);

    @BeforeEach
    void eleccionEnConfiguracion() {
        when(elecciones.bloquear("E-1")).thenReturn(Optional.of(new Eleccion(
                1L,
                "E-1",
                "Elección",
                DatosElectorales.calendario(),
                EstadoEleccion.CONFIGURACION,
                0,
                AHORA,
                AHORA)));
        when(centros.buscar(1, "C-1")).thenReturn(Optional.of(CENTRO));
        when(centros.guardar(any())).thenAnswer(llamada -> llamada.getArgument(0));
        when(centros.buscarConOcupacion(1, "C-1"))
                .thenReturn(Optional.of(new CentroConOcupacion(CENTRO, 0, 0, 0)));
        when(territorios.buscarMunicipio("0901"))
                .thenReturn(Optional.of(new MunicipioResumen("0901", "Quetzaltenango", "09")));
        when(territorios.buscarMunicipio("0101"))
                .thenReturn(Optional.of(new MunicipioResumen("0101", "Guatemala", "01")));
    }

    @Test
    void rechazaUnMunicipioInexistenteODeOtroDepartamentoSinAbrirTransaccion() {
        CrearCentroUseCase crear = new CrearCentroUseCase(
                validador, elecciones, centros, transaccion, Clock.fixed(AHORA, ZoneOffset.UTC));

        for (String municipio : List.of("9999", "0901"))
            assertThatThrownBy(() -> crear.ejecutar(datos("01", municipio)))
                    .isInstanceOfSatisfying(BusinessRuleException.class, error ->
                            assertThat(error.getCode()).isEqualTo("municipio-invalido"));
        verify(elecciones, never()).bloquear(anyString());
    }

    @Test
    void creaElCentroEnLaEleccionBloqueada() {
        Centro creado = new CrearCentroUseCase(
                validador, elecciones, centros, transaccion, Clock.fixed(AHORA, ZoneOffset.UTC))
                .ejecutar(datos("09", "0901"))
                .centro();

        assertThat(creado).isEqualTo(new Centro(
                null, 1, "C-1", "Centro", "Parque", "09", "0901", AHORA));
        verify(elecciones).bloquear("E-1");
    }

    @Test
    void noRetiraElUltimoCentroDeUnMunicipioConCandidaturasActivas() {
        when(candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);

        exigeCentro(() -> eliminar().ejecutar("E-1", "C-1"));
        exigeCentro(() -> modificar().ejecutar(datos("09", "0901")));
        verify(centros, never()).eliminar(anyLong());
        verify(centros, never()).guardar(any());
    }

    @Test
    void permiteCambiarLosDatosSinCambiarElMunicipio() {
        when(candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);

        modificar().ejecutar(datos("01", "0101"));

        verify(centros).guardar(any());
    }

    @Test
    void retiraElCentroSiHayOtroOSiNoHayCandidaturas() {
        eliminar().ejecutar("E-1", "C-1");
        verify(centros).eliminar(5);

        when(candidaturas.hayAlcaldiaActiva(1, "0101")).thenReturn(true);
        when(centros.hayOtroEnMunicipio(CENTRO)).thenReturn(true);
        modificar().ejecutar(datos("09", "0901"));
        verify(centros).guardar(any());
    }

    private EliminarCentroUseCase eliminar() {
        return new EliminarCentroUseCase(proteccion, elecciones, centros);
    }

    private ModificarCentroUseCase modificar() {
        return new ModificarCentroUseCase(
                validador, proteccion, elecciones, centros, transaccion);
    }

    private static DatosCentroCommand datos(String departamento, String municipio) {
        return new DatosCentroCommand(
                "E-1", "C-1", "Centro", "Parque", departamento, municipio);
    }

    private static void exigeCentro(Runnable operacion) {
        assertThatThrownBy(operacion::run)
                .isInstanceOfSatisfying(ConflictException.class, error ->
                        assertThat(error.getCode()).isEqualTo("centro-requerido"));
    }
}
