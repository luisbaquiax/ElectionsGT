package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;

record EmpadronamientoResponse(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        OffsetDateTime registradoEn) {

    static EmpadronamientoResponse desde(EmpadronamientoDetalle detalle) {
        Centro centro = detalle.centro();
        return new EmpadronamientoResponse(
                detalle.empadronamiento().municipio(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                detalle.mesa(),
                HoraGuatemala.desde(detalle.empadronamiento().registradoEn()));
    }
}
