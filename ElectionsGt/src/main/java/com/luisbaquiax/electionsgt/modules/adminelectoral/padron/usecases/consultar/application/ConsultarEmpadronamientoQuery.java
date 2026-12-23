package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.application;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

public record ConsultarEmpadronamientoQuery(String eleccion, Cui ciudadano) {
}
