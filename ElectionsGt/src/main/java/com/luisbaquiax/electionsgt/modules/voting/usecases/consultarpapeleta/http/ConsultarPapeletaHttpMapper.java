package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaQuery;
import com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.application.ConsultarPapeletaResult;
import com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.http.ConsultarPapeletaResponse.Opcion;

import java.util.List;

final class ConsultarPapeletaHttpMapper {

    private ConsultarPapeletaHttpMapper() {
    }

    static ConsultarPapeletaQuery aQuery(String codigo, Cui ciudadano) {
        return new ConsultarPapeletaQuery(codigo, ciudadano);
    }

    static ConsultarPapeletaResponse aResponse(ConsultarPapeletaResult papeleta) {
        return new ConsultarPapeletaResponse(
                papeleta.eleccion(),
                papeleta.municipio(),
                papeleta.yaVoto(),
                opciones(papeleta, Cargo.PRESIDENCIA),
                opciones(papeleta, Cargo.ALCALDIA));
    }

    private static List<Opcion> opciones(ConsultarPapeletaResult papeleta, Cargo cargo) {
        return papeleta.candidaturas().stream()
                .filter(candidatura -> candidatura.cargo() == cargo)
                .map(ConsultarPapeletaHttpMapper::opcion)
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
