package com.luisbaquiax.electionsgt.modules.voting.usecases.verificarresultados.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;

record VerificarResultadosResponse(
        EstadoPublicacion estado,
        long participaciones,
        long papeletas,
        boolean coincide,
        Pagina<TotalResponse> ambitos) {

    record TotalResponse(
            Cargo cargo,
            Nivel nivel,
            String departamento,
            String municipio,
            long papeletas,
            long votos,
            boolean coincide) {
    }
}
