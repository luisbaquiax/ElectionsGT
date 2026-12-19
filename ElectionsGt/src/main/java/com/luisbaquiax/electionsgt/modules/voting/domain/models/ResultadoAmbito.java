package com.luisbaquiax.electionsgt.modules.voting.domain.models;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;

import java.math.BigDecimal;
import java.util.List;

/** Resultado de un cargo en un ámbito, con las candidaturas de más a menos votos. */
public record ResultadoAmbito(
        Cargo cargo,
        Nivel nivel,
        String departamento,
        String municipio,
        List<VotosCandidatura> candidaturas,
        long enBlanco) {

    public record VotosCandidatura(CandidaturaResumen candidatura, long votos) {
    }

    /** Cada papeleta tiene una selección por cargo: la suma es el total de papeletas. */
    public long papeletas() {
        return enBlanco + candidaturas.stream().mapToLong(VotosCandidatura::votos).sum();
    }

    /** Porcentaje sobre todas las papeletas del ámbito, incluidos los votos en blanco. */
    public BigDecimal porcentaje(long votos) {
        return Porcentaje.de(votos, papeletas());
    }
}
