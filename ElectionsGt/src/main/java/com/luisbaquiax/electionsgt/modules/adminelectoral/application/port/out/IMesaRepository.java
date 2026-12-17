package com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Mesa;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface IMesaRepository {

    Optional<Mesa> buscar(long centroId, String codigo);

    Pagina<Mesa> listar(long centroId, SolicitudPagina solicitud);

    /** Lanza {@code ConflictException} si el código se repite en el centro. */
    Mesa guardar(Mesa mesa);

    void eliminar(long id);
}
