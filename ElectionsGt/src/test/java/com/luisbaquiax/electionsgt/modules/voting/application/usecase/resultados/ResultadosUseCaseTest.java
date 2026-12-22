package com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.renap.application.api.DepartamentoResumen;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.electionsgt.modules.renap.application.api.MunicipioResumen;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ExternalServiceTimeoutException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadosPdf;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Conteo;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ResultadosUseCaseTest {

    private static final FiltroResultados TODOS = FiltroResultados.todos();
    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 100);

    private final EscenarioVotacion escenario = new EscenarioVotacion();
    private final IResultadoRepository resultados = mock(IResultadoRepository.class);
    private final ITerritorioLookup territorios = mock(ITerritorioLookup.class);
    private final IResultadosPdf pdf = mock(IResultadosPdf.class);
    private final ConsultarResultados consultar = new ConsultarResultados(
            escenario.elecciones, escenario.candidaturas, resultados);
    private final PublicarResultadosUseCase publicar = new PublicarResultadosUseCase(
            escenario.elecciones,
            escenario.control,
            resultados,
            Clock.fixed(CIERRE, ZoneOffset.UTC));

    @BeforeEach
    void sembrar() {
        estado(EstadoPublicacion.SIN_PUBLICAR);
        when(escenario.candidaturas.listarAprobadas(1)).thenReturn(List.of(
                new CandidaturaResumen(
                        10, Cargo.PRESIDENCIA, null, "Nombre", "Partido", "PAR", 3)));
        when(escenario.padron.contarPorMunicipio(1)).thenReturn(List.of(
                new EmpadronadosMunicipio("01", "0101", 3),
                new EmpadronadosMunicipio("01", "0102", 2),
                new EmpadronadosMunicipio("09", "0901", 1)));
        when(escenario.papeletas.contarPorMunicipio(1)).thenReturn(Map.of("0101", 3L));
        when(escenario.participaciones.contar(1)).thenReturn(3L);
        when(resultados.listar(1, TODOS)).thenReturn(List.of(
                conteo(Nivel.NACIONAL, null, null, 10L, 2),
                conteo(Nivel.NACIONAL, null, null, null, 1),
                conteo(Nivel.DEPARTAMENTAL, "01", null, 10L, 2),
                conteo(Nivel.DEPARTAMENTAL, "01", null, null, 1),
                conteo(Nivel.MUNICIPAL, "01", "0102", 10L, 0),
                conteo(Nivel.MUNICIPAL, "01", "0102", null, 0)));
    }

    @Test
    void calculaPorcentajesSobreTodasLasPapeletasDelAmbito() {
        estado(EstadoPublicacion.PRELIMINAR);

        List<ResultadoAmbito> ambitos = consultar.publicados("E-1", TODOS).ambitos();

        assertThat(ambitos).extracting(ResultadoAmbito::nivel)
                .containsExactly(Nivel.NACIONAL, Nivel.DEPARTAMENTAL, Nivel.MUNICIPAL);
        ResultadoAmbito nacional = ambitos.getFirst();
        assertThat(nacional.papeletas()).isEqualTo(3);
        assertThat(nacional.porcentaje(2)).isEqualTo("66.67");
        assertThat(nacional.porcentaje(nacional.enBlanco())).isEqualTo("33.33");
        ResultadoAmbito vacio = ambitos.getLast();
        assertThat(vacio.candidaturas()).hasSize(1);
        assertThat(vacio.porcentaje(0)).isEqualTo("0.00");
    }

    @Test
    void noMuestraResultadosSinPublicar() {
        fallaCon("resultados-no-publicados", () -> consultar.publicados("E-1", TODOS));
        when(resultados.buscar(1)).thenReturn(Optional.empty());
        fallaCon("resultados-no-publicados", () -> consultar.definitivos("E-1", TODOS));
        fallaCon("eleccion-no-encontrada", () -> consultar.publicados("OTRA", TODOS));
    }

    @Test
    void publicaPreliminaresYLuegoDefinitivos() {
        Publicacion preliminar = publicar.ejecutar("E-1", EstadoPublicacion.PRELIMINAR);

        assertThat(preliminar.preliminarEn()).isEqualTo(CIERRE);
        verify(escenario.control, never()).marcarPublicada(anyLong());

        when(resultados.bloquear(1)).thenReturn(Optional.of(preliminar));
        Publicacion definitiva = publicar.ejecutar("E-1", EstadoPublicacion.DEFINITIVO);
        assertThat(definitiva.definitivaEn()).isEqualTo(CIERRE);
        verify(resultados).actualizar(definitiva);
        verify(escenario.control).marcarPublicada(1);
    }

    @Test
    void rechazaPublicarFueraDeOrdenORepetir() {
        fallaCon("publicacion-no-permitida",
                () -> publicar.ejecutar("E-1", EstadoPublicacion.DEFINITIVO));
        estado(EstadoPublicacion.PRELIMINAR);
        fallaCon("publicacion-no-permitida",
                () -> publicar.ejecutar("E-1", EstadoPublicacion.PRELIMINAR));
        estado(EstadoPublicacion.DEFINITIVO);
        fallaCon("publicacion-no-permitida",
                () -> publicar.ejecutar("E-1", EstadoPublicacion.DEFINITIVO));
        when(resultados.bloquear(1)).thenReturn(Optional.empty());
        fallaCon("escrutinio-no-disponible",
                () -> publicar.ejecutar("E-1", EstadoPublicacion.PRELIMINAR));
        fallaCon("eleccion-no-encontrada",
                () -> publicar.ejecutar("OTRA", EstadoPublicacion.PRELIMINAR));
        verify(resultados, never()).actualizar(any());
    }

    @Test
    void laVerificacionComparaPapeletasYVotos() {
        Verificacion correcta = verificar();
        assertThat(correcta.coincide()).isTrue();
        assertThat(correcta.ambitos().total()).isEqualTo(3);
        assertThat(correcta.ambitos().contenido().getFirst().papeletas()).isEqualTo(3);

        when(escenario.participaciones.contar(1)).thenReturn(4L);
        assertThat(verificar().coincide()).isFalse();

        when(escenario.papeletas.contarPorMunicipio(1)).thenReturn(
                Map.of("0101", 3L, "0102", 1L));
        Verificacion descuadrada = verificar();
        assertThat(descuadrada.coincide()).isFalse();
        assertThat(descuadrada.ambitos().contenido().getLast().coincide()).isFalse();
    }

    @Test
    void laVerificacionExigeElEscrutinio() {
        when(resultados.buscar(1)).thenReturn(Optional.empty());

        fallaCon("escrutinio-no-disponible", this::verificar);
        fallaCon("eleccion-no-encontrada", () -> verificador().verificar("OTRA", PAGINA));
    }

    @Test
    void exportaLosDefinitivosConLosNombresDeLosTerritorios() {
        estado(EstadoPublicacion.DEFINITIVO);
        when(territorios.listarDepartamentos()).thenReturn(List.of(
                new DepartamentoResumen("01", "Guatemala")));
        when(territorios.listarMunicipios("01")).thenReturn(List.of(
                new MunicipioResumen("0102", "Santa Catarina Pinula", "01")));

        exportar();

        verify(pdf).generar(
                consultar.definitivos("E-1", TODOS),
                Map.of("01", "Guatemala", "0102", "Santa Catarina Pinula"));
    }

    @Test
    void siElRegistroFallaExportaConCodigos() {
        estado(EstadoPublicacion.DEFINITIVO);
        when(territorios.listarDepartamentos()).thenThrow(
                new ExternalServiceTimeoutException("renap-sin-respuesta", "Sin respuesta.", null));

        exportar();

        verify(pdf).generar(consultar.definitivos("E-1", TODOS), Map.of());
    }

    @Test
    void noConsultaElRegistroSiSoloHayResultadosNacionales() {
        estado(EstadoPublicacion.DEFINITIVO);
        when(resultados.listar(1, TODOS)).thenReturn(List.of(
                conteo(Nivel.NACIONAL, null, null, null, 1)));

        exportar();

        verifyNoInteractions(territorios);
    }

    @Test
    void noExportaLosPreliminares() {
        estado(EstadoPublicacion.PRELIMINAR);

        fallaCon("pdf-no-disponible", this::exportar);
        verifyNoInteractions(pdf);
    }

    private void exportar() {
        new ExportarResultadosUseCase(consultar, territorios, pdf).ejecutar("E-1", TODOS);
    }

    private Verificacion verificar() {
        return verificador().verificar("E-1", PAGINA);
    }

    private VerificarResultados verificador() {
        return new VerificarResultados(
                escenario.elecciones,
                escenario.padron,
                escenario.participaciones,
                escenario.papeletas,
                resultados);
    }

    private void estado(EstadoPublicacion estado) {
        Optional<Publicacion> publicacion = Optional.of(
                new Publicacion(1, estado, CIERRE, CIERRE, CIERRE));
        when(resultados.buscar(1)).thenReturn(publicacion);
        when(resultados.bloquear(1)).thenReturn(publicacion);
    }

    private static Conteo conteo(
            Nivel nivel,
            String departamento,
            String municipio,
            Long candidatura,
            long votos) {

        return new Conteo(
                Cargo.PRESIDENCIA, nivel, departamento, municipio, candidatura, votos);
    }
}
