package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.util.List;
import java.util.Optional;

public interface ICandidaturaRepository {

    Optional<Candidatura> buscar(long id);

    /** La candidatura no rechazada del ciudadano en la elección. */
    Optional<Candidatura> buscarActivaDe(long eleccionId, Cui ciudadano);

    /** La candidatura no rechazada del partido a ese cargo. Municipio nulo: presidencia. */
    Optional<Candidatura> buscarActivaEnCargo(long partidoId, Cargo cargo, String municipio);

    Pagina<Candidatura> listar(FiltroCandidaturas filtro, SolicitudPagina solicitud);

    /** Las aprobadas a presidencia, seguidas de las aprobadas a la alcaldía del municipio. */
    List<Candidatura> listarPapeleta(long eleccionId, String municipio);

    List<Candidatura> listarAprobadas(long eleccionId);

    /** Lanza la excepción del dato único repetido o {@code StaleRequestVersionException}. */
    Candidatura guardar(Candidatura candidatura);
}
