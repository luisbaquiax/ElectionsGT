package com.luisbaquiax.electionsgt.modules.voting.application.port.out;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.Papeleta;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.VotosMunicipio;

import java.util.List;
import java.util.Map;

public interface IPapeletaRepository {

    void guardar(Papeleta papeleta);

    /** Papeletas aceptadas por código de municipio. Omite los municipios sin papeletas. */
    Map<String, Long> contarPorMunicipio(long eleccionId);

    List<VotosMunicipio> contarSelecciones(long eleccionId);
}
