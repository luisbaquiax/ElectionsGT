package com.luisbaquiax.electionsgt.modules.voting.usecases.exportarresultados.application;

import com.luisbaquiax.electionsgt.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.electionsgt.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioResultados.TODOS;
import static com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioResultados.conteo;
import static com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ExportarResultadosUseCaseTest {

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final ITerritorioLookup territorios = mock(ITerritorioLookup.class);
    private final IResultadosPdf pdf = mock(IResultadosPdf.class);

    @Test
    void exportaLosDefinitivosConLosNombresDeLosTerritorios() {
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala")));
        when(territorios.listarMunicipios("01")).thenReturn(List.of(
                new MunicipioResumen("0102", "Santa Catarina Pinula", "01")));

        exportar();

        verify(pdf).generar(
                escenario.lector.definitivos("E-1", TODOS),
                Map.of("01", "Guatemala", "0102", "Santa Catarina Pinula"));
    }

    @Test
    void siElRegistroFallaExportaConCodigos() {
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        when(territorios.listarDepartamentos()).thenThrow(
                new ExternalServiceTimeoutException("renap-sin-respuesta", "Sin respuesta.", null));

        exportar();

        verify(pdf).generar(escenario.lector.definitivos("E-1", TODOS), Map.of());
    }

    @Test
    void noConsultaElRegistroSiSoloHayResultadosNacionales() {
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        when(escenario.resultados.listar(1, TODOS)).thenReturn(List.of(
                conteo(Nivel.NACIONAL, null, null, null, 1)));

        exportar();

        verifyNoInteractions(territorios);
    }

    @Test
    void noExportaLosPreliminares() {
        escenario.estado(EstadoPublicacion.PRELIMINAR);

        fallaCon("pdf-no-disponible", this::exportar);
        verifyNoInteractions(pdf);
    }

    private void exportar() {
        new ExportarResultadosUseCase(escenario.lector, territorios, pdf)
                .ejecutar(new ExportarResultadosQuery("E-1", TODOS));
    }
}
