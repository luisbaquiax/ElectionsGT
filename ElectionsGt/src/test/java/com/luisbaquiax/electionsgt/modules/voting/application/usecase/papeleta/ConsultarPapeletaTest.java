package com.luisbaquiax.electionsgt.modules.voting.application.usecase.papeleta;

import com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion.CUI;
import static com.luisbaquiax.electionsgt.modules.voting.application.usecase.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class ConsultarPapeletaTest {

    private final EscenarioVotacion escenario = new EscenarioVotacion();
    private final ConsultarPapeleta consultar = new ConsultarPapeleta(
            escenario.elecciones,
            escenario.padron,
            escenario.candidaturas,
            escenario.participaciones);

    @Test
    void muestraLasOpcionesDelMunicipioAsignadoYSiYaVoto() {
        PapeletaDisponible papeleta = consultar.propia("E-1", CUI);

        assertThat(papeleta.municipio()).isEqualTo("0101");
        assertThat(papeleta.candidaturas()).hasSize(2);
        assertThat(papeleta.yaVoto()).isFalse();

        when(escenario.participaciones.existe(1, CUI)).thenReturn(true);
        assertThat(consultar.propia("E-1", CUI).yaVoto()).isTrue();
    }

    @Test
    void exigeEleccionYEmpadronamiento() {
        fallaCon("eleccion-no-encontrada", () -> consultar.propia("OTRA", CUI));

        when(escenario.padron.buscar(1, CUI)).thenReturn(Optional.empty());
        fallaCon("no-empadronado", () -> consultar.propia("E-1", CUI));
    }
}
