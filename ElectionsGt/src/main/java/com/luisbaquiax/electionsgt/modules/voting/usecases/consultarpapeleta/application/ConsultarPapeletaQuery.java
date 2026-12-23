package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

public record ConsultarPapeletaQuery(String eleccion, Cui ciudadano) {
}
