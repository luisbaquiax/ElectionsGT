package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

/** El ciudadano autenticado, según su token. */
public record EmpadronarCommand(String eleccion, Cui ciudadano) {
}
