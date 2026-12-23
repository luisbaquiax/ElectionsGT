package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;

import java.util.List;

/** Opciones del ciudadano. Saber que ya votó no revela qué eligió. */
public record ConsultarPapeletaResult(
        String eleccion,
        String municipio,
        boolean yaVoto,
        List<CandidaturaResumen> candidaturas) {
}
