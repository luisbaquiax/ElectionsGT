package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.participacion;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ParticipacionAmbito;

import java.math.BigDecimal;

/** Departamento y municipio son nulos en los niveles que no los usan. */
record ParticipacionResponse(
        Nivel nivel,
        String departamento,
        String municipio,
        long empadronados,
        long papeletas,
        BigDecimal porcentajeParticipacion,
        long abstencion,
        BigDecimal porcentajeAbstencion) {

    static ParticipacionResponse desde(ParticipacionAmbito ambito) {
        return new ParticipacionResponse(
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                ambito.empadronados(),
                ambito.papeletas(),
                ambito.porcentajeParticipacion(),
                ambito.abstencion(),
                ambito.porcentajeAbstencion());
    }
}
