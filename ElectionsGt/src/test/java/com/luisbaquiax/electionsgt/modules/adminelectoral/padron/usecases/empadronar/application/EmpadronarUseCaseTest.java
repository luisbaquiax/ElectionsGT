package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CiudadanoEmpadronado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.validators.ValidadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.DatosElectorales;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ICiudadanoLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EmpadronarUseCaseTest {

    private static final Cui CUI = new Cui("1000000000101");
    private static final Instant LIMITE = DatosElectorales.LIMITE_EMPADRONAMIENTO;
    private static final Instant AHORA = LIMITE.minusSeconds(1);

    private final EscenarioSolicitudes escenario = new EscenarioSolicitudes();
    private final ICiudadanoLookup ciudadanos = mock(ICiudadanoLookup.class);
    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);
    private final IPadronRepository padron = mock(IPadronRepository.class);

    @BeforeEach
    void preparar() {
        escenario.eleccionEn(EstadoEleccion.PROGRAMADA);
        ciudadano(LocalDate.of(1980, 1, 1), true);
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
        when(mesas.buscarConMasLugares(1, "0101")).thenReturn(Optional.of(8L));
        when(mesas.ocuparLugar(8)).thenReturn(true);
        Empadronamiento guardado = empadronamiento(30L);
        Centro centro = new Centro(
                4L, 1, "C-1", "Escuela", "Parque", "01", "0101", AHORA);
        when(padron.guardar(any())).thenReturn(guardado);
        when(padron.buscar(1, CUI)).thenReturn(Optional.of(
                new EmpadronamientoDetalle(guardado, centro, "M-1")));
    }

    @Test
    void registraLoVerificadoYAvisaConElCentroYLaMesa() {
        EmpadronarResult resultado = empadronar(AHORA);

        assertThat(resultado.mesa()).isEqualTo("M-1");
        verify(padron).guardar(empadronamiento(null));
        verify(escenario.eventos).publishEvent(new CiudadanoEmpadronado(
                30, "Elección", CUI, "Escuela", "Parque", "M-1", AHORA));
    }

    @Test
    void rechazaDesdeElInstanteDelLimiteSinConsultarRenap() {
        rechaza("plazo-vencido", LIMITE);
        verifyNoInteractions(ciudadanos);
    }

    @Test
    void exigeUnaEleccionProgramada() {
        for (EstadoEleccion estado : EstadoEleccion.values())
            if (estado != EstadoEleccion.PROGRAMADA) {
                escenario.eleccionEn(estado);
                rechaza("eleccion-estado-no-permitido", AHORA);
            }
        verifyNoInteractions(ciudadanos);
    }

    @Test
    void repiteLasReglasDentroDeLaTransaccion() {
        escenario.bloqueadaEn(EstadoEleccion.ABIERTA);
        rechaza("eleccion-estado-no-permitido", AHORA);

        escenario.eleccionEn(EstadoEleccion.PROGRAMADA);
        when(padron.existe(1, CUI)).thenReturn(false, true);
        rechaza("ya-empadronado", AHORA);
    }

    @Test
    void rechazaAQuienYaEstaEmpadronadoSinConsultarRenap() {
        when(padron.existe(1, CUI)).thenReturn(true);

        rechaza("ya-empadronado", AHORA);
        verifyNoInteractions(ciudadanos);
    }

    @Test
    void rechazaAQuienNoEsElegible() {
        ciudadano(LocalDate.of(2009, 6, 28), true);
        rechaza("ciudadano-menor-de-edad", AHORA);

        ciudadano(LocalDate.of(1980, 1, 1), false);
        rechaza("ciudadano-inhabilitado", AHORA);

        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.empty());
        rechaza("ciudadano-no-encontrado", AHORA);
    }

    @Test
    void unFalloDeRenapNoRegistraNada() {
        when(ciudadanos.buscarPorCui(CUI)).thenThrow(
                new ExternalServiceTimeoutException(
                        "renap-sin-respuesta", "Sin respuesta.", null));

        rechaza("renap-sin-respuesta", AHORA);
    }

    @Test
    void rechazaUnaEleccionInexistente() {
        fallaCon("eleccion-no-encontrada", () -> casoDeUso(AHORA)
                .ejecutar(new EmpadronarCommand("OTRA", CUI)));
    }

    private void rechaza(String codigo, Instant ahora) {
        fallaCon(codigo, () -> empadronar(ahora));
        verify(mesas, never()).ocuparLugar(anyLong());
        verify(padron, never()).guardar(any());
        verifyNoInteractions(escenario.eventos);
    }

    private EmpadronarResult empadronar(Instant ahora) {
        return casoDeUso(ahora).ejecutar(new EmpadronarCommand("E-1", CUI));
    }

    private EmpadronarUseCase casoDeUso(Instant ahora) {
        Clock reloj = Clock.fixed(ahora, ZoneOffset.UTC);
        EmpadronarValidator validator = new EmpadronarValidator(padron, reloj);
        EmpadronarTransaccion transaccion = new EmpadronarTransaccion(
                escenario.elecciones,
                padron,
                validator,
                new AsignadorMesa(centros, mesas, padron),
                escenario.eventos,
                reloj);
        return new EmpadronarUseCase(
                escenario.elecciones,
                validator,
                new ValidadorCiudadano(ciudadanos),
                transaccion,
                reloj);
    }

    private void ciudadano(LocalDate nacimiento, boolean habilitado) {
        when(ciudadanos.buscarPorCui(CUI)).thenReturn(Optional.of(new CiudadanoResumen(
                CUI, "Ana", "Pérez", nacimiento, "01", "0101", habilitado)));
    }

    private static Empadronamiento empadronamiento(Long id) {
        return new Empadronamiento(id, 1, CUI, 8, "0101", true, AHORA, AHORA);
    }
}
