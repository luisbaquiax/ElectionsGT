package com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.http;

import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.application.PublicarResultadosCommand;
import com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.application.PublicarResultadosResult;

final class PublicarResultadosHttpMapper {

    private PublicarResultadosHttpMapper() {
    }

    static PublicarResultadosCommand aCommand(String codigo, PublicarResultadosRequest request) {
        return new PublicarResultadosCommand(codigo, EstadoPublicacion.valueOf(request.estado()));
    }

    static PublicarResultadosResponse aResponse(PublicarResultadosResult result) {
        return new PublicarResultadosResponse(
                result.eleccion(),
                result.estado(),
                HoraGuatemala.desde(result.publicadoEn()));
    }
}
