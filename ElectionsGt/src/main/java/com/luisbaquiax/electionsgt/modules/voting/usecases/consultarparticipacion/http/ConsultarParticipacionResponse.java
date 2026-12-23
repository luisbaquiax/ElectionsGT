package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarparticipacion.http;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;

import java.math.BigDecimal;

/** Departamento y municipio son nulos en los niveles que no los usan. */
record ConsultarParticipacionResponse(
        Nivel nivel,
        String departamento,
        String municipio,
        long empadronados,
        long papeletas,
        BigDecimal porcentajeParticipacion,
        long abstencion,
        BigDecimal porcentajeAbstencion) {
}
