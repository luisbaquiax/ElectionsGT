package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application.EmpadronarResult;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class EmpadronarHttpMapper {

    private EmpadronarHttpMapper() {
    }

    static EmpadronarResponse aResponse(EmpadronarResult result) {
        return new EmpadronarResponse(
                result.municipio(),
                result.centro(),
                result.nombreCentro(),
                result.direccion(),
                result.mesa(),
                HoraGuatemala.desde(result.registradoEn()));
    }
}
