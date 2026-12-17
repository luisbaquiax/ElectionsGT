package com.luisbaquiax.electionsgt.modules.voting.application.usecase.papeleta;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;

import java.util.List;

/** Opciones del ciudadano. Saber que ya votó no revela qué eligió. */
public record PapeletaDisponible(
        String eleccion,
        String municipio,
        boolean yaVoto,
        List<CandidaturaResumen> candidaturas) {
}
