package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface IPartidoRepository {

    Optional<Partido> buscar(long id);

    List<Partido> buscarTodos(Collection<Long> ids);

    /** El partido no rechazado que representa el ciudadano en la elección. */
    Optional<Partido> buscarActivoDe(long eleccionId, Cui representante);

    /** Sin distinguir mayúsculas ni espacios en los extremos. */
    List<Partido> buscarActivosConNombreOSiglas(long eleccionId, String nombre, String siglas);

    Pagina<Partido> listar(FiltroPartidos filtro, SolicitudPagina solicitud);

    /** Lanza {@code ConflictException} si se repite un dato único o cambió la versión. */
    Partido guardar(Partido partido);
}
