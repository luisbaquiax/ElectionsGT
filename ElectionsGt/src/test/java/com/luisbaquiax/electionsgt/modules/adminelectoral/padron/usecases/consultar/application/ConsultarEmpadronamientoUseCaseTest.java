package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.EscenarioSolicitudes.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ConsultarEmpadronamientoUseCaseTest {

    private static final Cui CUI = new Cui("1000000000101");

    private final EscenarioSolicitudes escenario = new EscenarioSolicitudes();
    private final IPadronRepository padron = mock(IPadronRepository.class);
    private final ConsultarEmpadronamientoUseCase consultar =
            new ConsultarEmpadronamientoUseCase(escenario.elecciones, padron);

    @Test
    void elCiudadanoConsultaSuAsignacion() {
        fallaCon("empadronamiento-no-encontrado", () -> consultar.ejecutar(query("E-1")));

        when(padron.buscar(1, CUI)).thenReturn(Optional.of(detalle()));
        ConsultarEmpadronamientoResult resultado = consultar.ejecutar(query("E-1"));

        assertThat(resultado.centro()).isEqualTo("C-1");
        assertThat(resultado.mesa()).isEqualTo("M-1");
        assertThat(resultado.municipio()).isEqualTo("0101");
    }

    @Test
    void rechazaUnaEleccionInexistente() {
        fallaCon("eleccion-no-encontrada", () -> consultar.ejecutar(query("OTRA")));
    }

    private static ConsultarEmpadronamientoQuery query(String eleccion) {
        return new ConsultarEmpadronamientoQuery(eleccion, CUI);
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
