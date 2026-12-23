package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface IEleccionRepository {

    Optional<Eleccion> buscar(String codigo);

    Optional<Eleccion> buscarPorId(long id);

    /** Bloqueo exclusivo: para cambiar la elección o su estructura. */
    Optional<Eleccion> bloquear(String codigo);

    Optional<Eleccion> bloquearPorId(long id);

    /** Bloqueo compartido: para operaciones que solo dependen del estado. */
    Optional<Eleccion> bloquearCompartida(String codigo);

    Optional<Eleccion> bloquearCompartidaPorId(long id);

    boolean existeSinPublicar();

    Pagina<Eleccion> listar(SolicitudPagina solicitud);

    /**
     * Lanza {@code ElectionCodeTakenException} si el código se repite
     * o {@code ElectionInProgressException} si ya hay otra en curso.
     */
    Eleccion guardar(Eleccion eleccion);
}
