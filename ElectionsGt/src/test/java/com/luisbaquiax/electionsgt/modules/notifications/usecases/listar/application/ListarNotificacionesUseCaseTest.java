package com.luisbaquiax.electionsgt.modules.notifications.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.TipoNotificacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ListarNotificacionesUseCaseTest {

    private final INotificacionRepository notificaciones = mock(INotificacionRepository.class);

    @Test
    void listaPorEstado() {
        Notificacion notificacion = new Notificacion(
                40L,
                "ana@example.com",
                TipoNotificacion.PARTIDO,
                5,
                "APROBADO",
                null,
                new Contenido("Asunto", Map.of()),
                EstadoEnvio.FALLIDA,
                1,
                "Sin conexión",
                Instant.parse("2027-01-15T14:30:00Z"),
                null);
        SolicitudPagina pagina = new SolicitudPagina(0, 20);
        when(notificaciones.listar(EstadoEnvio.PENDIENTE, pagina))
                .thenReturn(new Pagina<>(List.of(notificacion), 0, 20, 1));

        Pagina<ListarNotificacionesResult> resultado =
                new ListarNotificacionesUseCase(notificaciones)
                        .ejecutar(new ListarNotificacionesQuery(EstadoEnvio.PENDIENTE, pagina));

        assertThat(resultado.total()).isEqualTo(1);
        assertThat(resultado.contenido().getFirst().destinatario()).isEqualTo("ana@example.com");
    }
}
