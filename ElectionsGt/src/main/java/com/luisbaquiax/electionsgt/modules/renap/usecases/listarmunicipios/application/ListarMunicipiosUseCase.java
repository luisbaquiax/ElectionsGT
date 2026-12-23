package com.luisbaquiax.electionsgt.modules.renap.usecases.listarmunicipios.application;

import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Catálogo de RENAP, guardado en caché por su adaptador. */
@Service
@RequiredArgsConstructor
public class ListarMunicipiosUseCase {

    private final ITerritorioLookup territorios;

    // Sin @Transactional a propósito: solo consulta RENAP y no toca la base (ADR 0004).
    public List<ListarMunicipiosResult> ejecutar(ListarMunicipiosQuery query) {
        return territorios.listarMunicipios(query.codigoDepartamento()).stream()
                .map(ListarMunicipiosResult::desde)
                .toList();
    }
}
