package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.Verificacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.TotalAmbito;

record VerificacionResponse(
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

        static TotalResponse desde(TotalAmbito total) {
            return new TotalResponse(
                    total.cargo(),
                    total.nivel(),
                    total.departamento(),
                    total.municipio(),
                    total.papeletas(),
                    total.votos(),
                    total.coincide());
        }
    }

    static VerificacionResponse desde(Verificacion verificacion) {
        return new VerificacionResponse(
                verificacion.estado(),
                verificacion.participaciones(),
                verificacion.papeletas(),
                verificacion.coincide(),
                verificacion.ambitos().convertir(TotalResponse::desde));
    }
}
