package com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models;

import java.util.List;

public record CandidaturaDetalle(
        Candidatura candidatura,
        Partido partido,
        String eleccion,
        List<Revision> historial) {
}
