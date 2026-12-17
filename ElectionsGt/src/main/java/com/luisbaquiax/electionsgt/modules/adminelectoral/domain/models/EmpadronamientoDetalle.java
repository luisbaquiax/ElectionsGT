package com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models;

public record EmpadronamientoDetalle(
        Empadronamiento empadronamiento,
        Centro centro,
        String mesa) {
}
