package com.luisbaquiax.electionsgt.modules.voting.usecases.escrutar.application;

import java.time.Instant;

public record EscrutarEleccionCommand(long eleccionId, Instant cerradaEn) {
}
