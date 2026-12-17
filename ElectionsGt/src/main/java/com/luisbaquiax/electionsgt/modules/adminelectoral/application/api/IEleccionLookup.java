package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import java.util.Optional;

public interface IEleccionLookup {

    Optional<EleccionResumen> buscar(String codigo);

    Optional<EleccionResumen> buscarPorId(long id);
}
