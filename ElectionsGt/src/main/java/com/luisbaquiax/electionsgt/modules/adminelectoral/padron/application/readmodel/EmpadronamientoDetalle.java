package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;

public record EmpadronamientoDetalle(
        Empadronamiento empadronamiento,
        Centro centro,
        String mesa) {
}
