package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.http;

import java.time.OffsetDateTime;

/** El centro y la mesa asignados. La fecha va en hora de Guatemala. */
record ConsultarEmpadronamientoResponse(
        String municipio,
        String centro,
        String nombreCentro,
        String direccion,
        String mesa,
        OffsetDateTime registradoEn) {
}
