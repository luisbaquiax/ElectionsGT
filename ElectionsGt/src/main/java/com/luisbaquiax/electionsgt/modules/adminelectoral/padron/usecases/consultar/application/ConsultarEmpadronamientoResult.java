package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;

import java.time.Instant;

/** Empadronamiento del ciudadano. */
public record ConsultarEmpadronamientoResult(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    static ConsultarEmpadronamientoResult desde(EmpadronamientoDetalle detalle) {
        Centro centro = detalle.centro();
        return new ConsultarEmpadronamientoResult(
                detalle.empadronamiento().municipio(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                detalle.mesa(),
                detalle.empadronamiento().registradoEn());
    }
}
