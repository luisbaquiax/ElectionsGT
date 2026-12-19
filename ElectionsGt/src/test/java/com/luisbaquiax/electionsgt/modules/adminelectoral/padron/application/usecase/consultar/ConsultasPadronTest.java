package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.usecase.consultar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.IOcupacionConsulta;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.ocupacion.ConsultarOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.NivelOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Ocupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultasPadronTest {

    private static final Cui CUI = new Cui("1000000000101");
    private static final FiltroUbicacion FILTRO = new FiltroUbicacion("01", null, null, null);
    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 20);

    private final EscenarioSolicitudes escenario = new EscenarioSolicitudes();
    private final IPadronRepository padron = mock(IPadronRepository.class);
    private final IOcupacionConsulta ocupacion = mock(IOcupacionConsulta.class);
    private final ConsultarPadron consultarPadron =
            new ConsultarPadron(escenario.elecciones, padron);
    private final ConsultarOcupacion consultarOcupacion =
            new ConsultarOcupacion(escenario.elecciones, ocupacion);

    @Test
    void elCiudadanoConsultaSuAsignacion() {
        fallaCon("empadronamiento-no-encontrado", () -> consultarPadron.propio("E-1", CUI));

        EmpadronamientoDetalle detalle = detalle();
        when(padron.buscar(1, CUI)).thenReturn(Optional.of(detalle));
        assertThat(consultarPadron.propio("E-1", CUI)).isEqualTo(detalle);
    }

    @Test
    void listaElPadronYLaOcupacionConSusFiltros() {
        Pagina<EmpadronamientoDetalle> empadronados =
                new Pagina<>(List.of(detalle()), 0, 20, 1);
        Pagina<Ocupacion> ocupados = new Pagina<>(
                List.of(new Ocupacion("01", null, null, null, null, 10, 4)), 0, 20, 1);
        when(padron.listar(1, FILTRO, PAGINA)).thenReturn(empadronados);
        when(ocupacion.listar(1, NivelOcupacion.DEPARTAMENTO, FILTRO, PAGINA))
                .thenReturn(ocupados);

        assertThat(consultarPadron.listar("E-1", FILTRO, PAGINA)).isEqualTo(empadronados);
        assertThat(consultarOcupacion.listar(
                "E-1", NivelOcupacion.DEPARTAMENTO, FILTRO, PAGINA)).isEqualTo(ocupados);
    }

    @Test
    void rechazanUnaEleccionInexistente() {
        fallaCon("eleccion-no-encontrada", () -> consultarPadron.propio("OTRA", CUI));
        fallaCon("eleccion-no-encontrada",
                () -> consultarPadron.listar("OTRA", FILTRO, PAGINA));
        fallaCon("eleccion-no-encontrada", () -> consultarOcupacion.listar(
                "OTRA", NivelOcupacion.MESA, FILTRO, PAGINA));
    }

    private static EmpadronamientoDetalle detalle() {
        return new EmpadronamientoDetalle(
                new Empadronamiento(
                        30L,
                        1,
                        CUI,
                        8,
                        "0101",
                        true,
                        EscenarioSolicitudes.AHORA,
                        EscenarioSolicitudes.AHORA),
                null,
                "M-1");
    }
}
