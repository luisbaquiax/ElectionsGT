package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import java.util.List;

public interface ICandidaturaLookup {

    /** Las aprobadas a presidencia, seguidas de las aprobadas a la alcaldía del municipio. */
    List<CandidaturaResumen> listarPapeleta(long eleccionId, String municipio);

    /** Todas las aprobadas de la elección, de ambos cargos. */
    List<CandidaturaResumen> listarAprobadas(long eleccionId);
}
