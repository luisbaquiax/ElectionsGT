package com.luisbaquiax.electionsgt.modules.voting.usecases.helpers;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.ElectionNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Busca la elección por código; la usan todos los casos de uso con código en la ruta. */
@Component
@RequiredArgsConstructor
public class BuscadorEleccion {

    private final IEleccionLookup elecciones;

    public EleccionResumen buscar(String codigo) {
        return elecciones.buscar(codigo).orElseThrow(ElectionNotFoundException::new);
    }
}
