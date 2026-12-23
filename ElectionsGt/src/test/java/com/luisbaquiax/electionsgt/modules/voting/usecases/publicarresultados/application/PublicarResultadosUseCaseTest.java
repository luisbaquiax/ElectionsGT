package com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioResultados;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Optional;

import static com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioVotacion.CIERRE;
import static com.luisbaquiax.electionsgt.modules.voting.usecases.EscenarioVotacion.fallaCon;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PublicarResultadosUseCaseTest {

    private final EscenarioResultados escenario = new EscenarioResultados();
    private final PublicarResultadosUseCase publicar = new PublicarResultadosUseCase(
            escenario.buscador,
            escenario.control,
            escenario.resultados,
            Clock.fixed(CIERRE, ZoneOffset.UTC));

    @Test
    void publicaPreliminaresYLuegoDefinitivos() {
        PublicarResultadosResult preliminar = publicar("E-1", EstadoPublicacion.PRELIMINAR);

        assertThat(preliminar.estado()).isEqualTo(EstadoPublicacion.PRELIMINAR);
        assertThat(preliminar.publicadoEn()).isEqualTo(CIERRE);
        verify(escenario.control, never()).marcarPublicada(anyLong());

        when(escenario.resultados.bloquear(1)).thenReturn(Optional.of(
                new Publicacion(1, EstadoPublicacion.PRELIMINAR, CIERRE, CIERRE, null)));
        PublicarResultadosResult definitiva = publicar("E-1", EstadoPublicacion.DEFINITIVO);
        assertThat(definitiva.publicadoEn()).isEqualTo(CIERRE);
        verify(escenario.resultados).actualizar(
                new Publicacion(1, EstadoPublicacion.DEFINITIVO, CIERRE, CIERRE, CIERRE));
        verify(escenario.control).marcarPublicada(1);
    }

    @Test
    void rechazaPublicarFueraDeOrdenORepetir() {
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.DEFINITIVO));
        escenario.estado(EstadoPublicacion.PRELIMINAR);
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.PRELIMINAR));
        escenario.estado(EstadoPublicacion.DEFINITIVO);
        fallaCon("publicacion-no-permitida",
                () -> publicar("E-1", EstadoPublicacion.DEFINITIVO));
        when(escenario.resultados.bloquear(1)).thenReturn(Optional.empty());
        fallaCon("escrutinio-no-disponible",
                () -> publicar("E-1", EstadoPublicacion.PRELIMINAR));
        fallaCon("eleccion-no-encontrada",
                () -> publicar("OTRA", EstadoPublicacion.PRELIMINAR));
        verify(escenario.resultados, never()).actualizar(any());
    }

    private PublicarResultadosResult publicar(String eleccion, EstadoPublicacion destino) {
        return publicar.ejecutar(new PublicarResultadosCommand(eleccion, destino));
    }
}
