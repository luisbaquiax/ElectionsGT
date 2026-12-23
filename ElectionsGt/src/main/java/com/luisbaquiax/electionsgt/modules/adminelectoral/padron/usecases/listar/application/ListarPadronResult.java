package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;

import java.time.Instant;

/** Datos individuales del padrón: solo para el administrador. */
public record ListarPadronResult(
        String cui,
        String departamento,
        String municipio,
        String centro,
        String mesa,
        Instant registradoEn) {

    static ListarPadronResult desde(EmpadronamientoDetalle detalle) {
        Centro centro = detalle.centro();
        return new ListarPadronResult(
                detalle.empadronamiento().ciudadano().valor(),
                centro.departamento(),
                detalle.empadronamiento().municipio(),
                centro.codigo(),
                detalle.mesa(),
                detalle.empadronamiento().registradoEn());
    }
}
