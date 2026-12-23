package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.port.out;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ICentroRepository {

    Optional<Centro> buscar(long eleccionId, String codigo);

    Optional<CentroConOcupacion> buscarConOcupacion(long eleccionId, String codigo);

    Pagina<CentroConOcupacion> listar(long eleccionId, SolicitudPagina solicitud);

    boolean hayOtroEnMunicipio(Centro centro);

    Set<String> municipiosConCentros(long eleccionId);

    List<String> codigosSinMesas(long eleccionId);

    /** Lanza {@code CenterCodeTakenException} si el código se repite en la elección. */
    Centro guardar(Centro centro);

    /** Elimina también sus mesas. */
    void eliminar(long id);
}
