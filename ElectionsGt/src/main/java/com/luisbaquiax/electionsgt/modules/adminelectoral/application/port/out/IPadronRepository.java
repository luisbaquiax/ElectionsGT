package com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.List;
import java.util.Optional;

public interface IPadronRepository {

    boolean existe(long eleccionId, Cui ciudadano);

    Optional<EmpadronamientoDetalle> buscar(long eleccionId, Cui ciudadano);

    Pagina<EmpadronamientoDetalle> listar(
            long eleccionId,
            FiltroUbicacion filtro,
            SolicitudPagina solicitud);

    List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId);

    /** Lanza {@code ConflictException} si el ciudadano ya está empadronado. */
    Empadronamiento guardar(Empadronamiento empadronamiento);
}
