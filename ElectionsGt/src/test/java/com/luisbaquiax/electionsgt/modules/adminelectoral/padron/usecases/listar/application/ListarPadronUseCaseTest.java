package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarPadronUseCaseTest {

    private static final Cui CUI = new Cui("1000000000101");
    private static final FiltroUbicacion FILTRO = new FiltroUbicacion("01", null, null, null);
    private static final SolicitudPagina PAGINA = new SolicitudPagina(0, 20);

    private final EscenarioSolicitudes escenario = new EscenarioSolicitudes();
    private final IPadronRepository padron = mock(IPadronRepository.class);
    private final ListarPadronUseCase listar =
            new ListarPadronUseCase(escenario.elecciones, padron);

    @Test
    void listaElPadronConSusFiltros() {
        when(padron.listar(1, FILTRO, PAGINA))
                .thenReturn(new Pagina<>(List.of(detalle()), 0, 20, 1));

        Pagina<ListarPadronResult> pagina = listar.ejecutar(query("E-1"));

        assertThat(pagina.total()).isEqualTo(1);
        assertThat(pagina.contenido().getFirst().cui()).isEqualTo(CUI.valor());
        assertThat(pagina.contenido().getFirst().mesa()).isEqualTo("M-1");
    }

    @Test
    void rechazaUnaEleccionInexistente() {
        fallaCon("eleccion-no-encontrada", () -> listar.ejecutar(query("OTRA")));
    }

    private static ListarPadronQuery query(String eleccion) {
        return new ListarPadronQuery(eleccion, "01", null, null, null, PAGINA);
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
                new Centro(4L, 1, "C-1", "Escuela", "Parque", "01", "0101",
                        EscenarioSolicitudes.AHORA),
                "M-1");
    }
}
