package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.http;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;

import java.time.OffsetDateTime;

/** Datos individuales del padrón: solo para el administrador. */
record PadronResponse(
        String cui,
        String departamento,
        String municipio,
        String centro,
        String mesa,
        OffsetDateTime registradoEn) {

    static PadronResponse desde(EmpadronamientoDetalle detalle) {
        Centro centro = detalle.centro();
        return new PadronResponse(
                detalle.empadronamiento().ciudadano().valor(),
                centro.departamento(),
                detalle.empadronamiento().municipio(),
                centro.codigo(),
                detalle.mesa(),
                HoraGuatemala.desde(detalle.empadronamiento().registradoEn()));
    }
}
