package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.papeleta;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.papeleta.PapeletaDisponible;

import java.util.List;

/** El voto en blanco también es una opción en ambos cargos. */
record PapeletaResponse(
        String eleccion,
        String municipio,
        boolean yaVoto,
        List<Opcion> presidencia,
        List<Opcion> alcaldia) {

    record Opcion(
            long candidaturaId,
            String nombre,
            String partido,
            String siglas,
            long fotografiaId) {
    }

    static PapeletaResponse desde(PapeletaDisponible papeleta) {
        return new PapeletaResponse(
                papeleta.eleccion(),
                papeleta.municipio(),
                papeleta.yaVoto(),
                opciones(papeleta, Cargo.PRESIDENCIA),
                opciones(papeleta, Cargo.ALCALDIA));
    }

    private static List<Opcion> opciones(PapeletaDisponible papeleta, Cargo cargo) {
        return papeleta.candidaturas().stream()
                .filter(candidatura -> candidatura.cargo() == cargo)
                .map(PapeletaResponse::opcion)
                .toList();
    }

    private static Opcion opcion(CandidaturaResumen candidatura) {
        return new Opcion(
                candidatura.id(),
                candidatura.nombre(),
                candidatura.partido(),
                candidatura.siglas(),
                candidatura.fotografiaId());
    }
}
