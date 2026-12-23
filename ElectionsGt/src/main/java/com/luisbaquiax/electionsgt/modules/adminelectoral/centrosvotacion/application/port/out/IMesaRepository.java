package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Mesa;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface IMesaRepository {

    Optional<Mesa> buscar(long centroId, String codigo);

    Pagina<Mesa> listar(long centroId, SolicitudPagina solicitud);

    /** La mesa del municipio con más lugares libres y, en empate, la de menor id. */
    Optional<Long> buscarConMasLugares(long eleccionId, String municipio);

    /** Devuelve {@code false} si la mesa ya está llena. Nunca excede su capacidad. */
    boolean ocuparLugar(long id);

    /** Lanza {@code TableCodeTakenException} si el código se repite en el centro. */
    Mesa guardar(Mesa mesa);

    void eliminar(long id);
}
