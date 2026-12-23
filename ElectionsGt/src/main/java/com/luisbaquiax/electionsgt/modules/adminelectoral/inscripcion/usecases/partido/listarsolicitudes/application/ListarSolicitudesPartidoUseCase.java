package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.partido.helpers.DetallePartidos;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El personal recibe todas las solicitudes; un ciudadano, solo las suyas. */
@Service
@RequiredArgsConstructor
public class ListarSolicitudesPartidoUseCase {

    private final IPartidoRepository partidos;
    private final DetallePartidos detalle;

    @Transactional(readOnly = true)
    public Pagina<ListarSolicitudesPartidoResult> ejecutar(ListarSolicitudesPartidoQuery query) {
        Solicitante solicitante = query.solicitante();
        Cui representante = solicitante.personal() ? null : solicitante.cui();
        Pagina<Partido> pagina = partidos.listar(
                new FiltroPartidos(null, query.estado(), representante),
                query.pagina());
        return new Pagina<>(
                detalle.de(pagina.contenido()).stream()
                        .map(ListarSolicitudesPartidoResult::desde)
                        .toList(),
                pagina.pagina(),
                pagina.tamano(),
                pagina.total());
    }
}
