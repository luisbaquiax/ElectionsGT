package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.application.ConsultarEmpadronamientoResult;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class ConsultarEmpadronamientoHttpMapper {

    private ConsultarEmpadronamientoHttpMapper() {
    }

    static ConsultarEmpadronamientoResponse aResponse(ConsultarEmpadronamientoResult result) {
        return new ConsultarEmpadronamientoResponse(
                result.municipio(),
                result.centro(),
                result.nombreCentro(),
                result.direccion(),
                result.mesa(),
                HoraGuatemala.desde(result.registradoEn()));
    }
}
