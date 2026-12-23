package com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;

public record PublicarResultadosCommand(String eleccion, EstadoPublicacion destino) {
}
