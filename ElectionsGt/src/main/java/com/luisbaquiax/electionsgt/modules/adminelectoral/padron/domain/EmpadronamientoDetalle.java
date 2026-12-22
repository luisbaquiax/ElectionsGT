package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.Centro;

public record EmpadronamientoDetalle(
        Empadronamiento empadronamiento,
        Centro centro,
        String mesa) {
}
