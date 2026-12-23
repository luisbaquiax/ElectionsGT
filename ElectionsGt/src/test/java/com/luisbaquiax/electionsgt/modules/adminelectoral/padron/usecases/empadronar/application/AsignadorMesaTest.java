package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.ICentroRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IMesaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AsignadorMesaTest {

    private static final Cui CUI = new Cui("1000000000101");

    private final ICentroRepository centros = mock(ICentroRepository.class);
    private final IMesaRepository mesas = mock(IMesaRepository.class);
    private final IPadronRepository padron = mock(IPadronRepository.class);
    private final AsignadorMesa asignador = new AsignadorMesa(centros, mesas, padron);

    @BeforeEach
    void preparar() {
        when(centros.municipiosConCentros(1)).thenReturn(Set.of("0101"));
    }

    @Test
    void ocupaUnLugarEnLaMesaElegida() {
        when(mesas.buscarConMasLugares(1, "0101")).thenReturn(Optional.of(8L));
        when(mesas.ocuparLugar(8)).thenReturn(true);

        assertThat(asignador.asignar(1, CUI, "0101")).isEqualTo(8);
    }

    @Test
    void siLaMesaSeLlenaPruebaLaSiguiente() {
        when(mesas.buscarConMasLugares(1, "0101"))
                .thenReturn(Optional.of(8L), Optional.of(9L));
        when(mesas.ocuparLugar(9)).thenReturn(true);

        assertThat(asignador.asignar(1, CUI, "0101")).isEqualTo(9);
        verify(mesas).ocuparLugar(8);
    }

    @Test
    void rechazaSiTodasSeLlenaron() {
        when(mesas.buscarConMasLugares(1, "0101"))
                .thenReturn(Optional.of(8L), Optional.empty());

        fallaCon("sin-cupo", () -> asignador.asignar(1, CUI, "0101"));
    }

    @Test
    void avisaSiElUltimoLugarLoOcupoElMismoCiudadano() {
        when(mesas.buscarConMasLugares(1, "0101")).thenReturn(Optional.empty());
        when(padron.existe(1, CUI)).thenReturn(true);

        fallaCon("ya-empadronado", () -> asignador.asignar(1, CUI, "0101"));
    }

    @Test
    void rechazaUnMunicipioSinCentros() {
        fallaCon("municipio-sin-centros", () -> asignador.asignar(1, CUI, "0102"));
        verify(mesas, never()).ocuparLugar(anyLong());
    }
}
