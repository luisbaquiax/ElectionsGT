package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronadosMunicipio;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out.FiltroUbicacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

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

    /** Lanza {@code AlreadyRegisteredToVoteException} si ya está empadronado. */
    Empadronamiento guardar(Empadronamiento empadronamiento);
}
