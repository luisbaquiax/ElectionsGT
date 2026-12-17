package com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.Optional;

public interface ICandidaturaRepository {

    Optional<Candidatura> buscar(long id);

    /** La candidatura no rechazada del ciudadano en la elección. */
    Optional<Candidatura> buscarActivaDe(long eleccionId, Cui ciudadano);

    /** La candidatura no rechazada del partido a ese cargo. Municipio nulo: presidencia. */
    Optional<Candidatura> buscarActivaEnCargo(long partidoId, Cargo cargo, String municipio);

    Pagina<Candidatura> listar(FiltroCandidaturas filtro, SolicitudPagina solicitud);

    /** Lanza {@code ConflictException} si se repite un dato único o cambió la versión. */
    Candidatura guardar(Candidatura candidatura);
}
