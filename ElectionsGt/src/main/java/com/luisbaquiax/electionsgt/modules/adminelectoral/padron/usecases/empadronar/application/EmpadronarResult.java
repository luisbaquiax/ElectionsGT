package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;

import java.time.Instant;

/** Empadronamiento recién registrado. */
public record EmpadronarResult(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    static EmpadronarResult desde(EmpadronamientoDetalle detalle) {
        Centro centro = detalle.centro();
        return new EmpadronarResult(
                detalle.empadronamiento().municipio(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                detalle.mesa(),
                detalle.empadronamiento().registradoEn());
    }
}
