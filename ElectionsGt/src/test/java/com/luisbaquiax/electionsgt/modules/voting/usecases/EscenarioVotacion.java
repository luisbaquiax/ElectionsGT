package com.luisbaquiax.electionsgt.modules.voting.usecases;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ElectionsException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.BuscadorEleccion;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Elección 1 ABIERTA; el ciudadano vota en 0101 por las candidaturas 10 y 20. */
public class EscenarioVotacion {

    public static final Cui CUI = new Cui("1000000000101");
    public static final Instant CIERRE = Instant.parse("2027-06-28T00:00:00Z");
    public static final long PRESIDENCIAL = 10;
    public static final long ALCALDE = 20;

    public final IEleccionControl control = mock(IEleccionControl.class);
    public final IEleccionLookup elecciones = mock(IEleccionLookup.class);
    public final IPadronLookup padron = mock(IPadronLookup.class);
    public final ICandidaturaLookup candidaturas = mock(ICandidaturaLookup.class);
    public final IParticipacionRepository participaciones = mock(IParticipacionRepository.class);
    public final IPapeletaRepository papeletas = mock(IPapeletaRepository.class);
    public final BuscadorEleccion buscador = new BuscadorEleccion(elecciones);

    public EscenarioVotacion() {
        eleccionEn(EstadoEleccion.ABIERTA);
        when(padron.buscar(1, CUI)).thenReturn(Optional.of(
                new EmpadronamientoResumen(5, "0101", 8)));
        when(candidaturas.listarPapeleta(1, "0101")).thenReturn(List.of(
                candidatura(PRESIDENCIAL, Cargo.PRESIDENCIA, null),
                candidatura(ALCALDE, Cargo.ALCALDIA, "0101")));
        when(participaciones.registrar(any())).thenReturn(true);
    }

    public void eleccionEn(EstadoEleccion estado) {
        EleccionResumen eleccion = new EleccionResumen(
                1, "E-1", "Elección", estado, CIERRE, CIERRE, CIERRE, CIERRE, CIERRE);
        when(control.bloquearCompartida("E-1")).thenReturn(eleccion);
        when(elecciones.buscar("E-1")).thenReturn(Optional.of(eleccion));
    }

    public static void fallaCon(String codigo, ThrowingCallable operacion) {
        assertThatExceptionOfType(ElectionsException.class)
                .isThrownBy(operacion)
                .returns(codigo, ElectionsException::getCode);
    }

    private static CandidaturaResumen candidatura(long id, Cargo cargo, String municipio) {
        return new CandidaturaResumen(id, cargo, municipio, "Nombre", "Partido", "PAR", 3);
    }
}
