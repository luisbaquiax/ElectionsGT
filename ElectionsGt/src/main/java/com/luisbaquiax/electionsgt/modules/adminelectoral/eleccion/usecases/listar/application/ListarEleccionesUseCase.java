package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.usecases.listar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** De la más reciente a la más antigua. */
@Service
@RequiredArgsConstructor
public class ListarEleccionesUseCase {

    private final IEleccionRepository elecciones;

    @Transactional(readOnly = true)
    public Pagina<ListarEleccionesResult> ejecutar(ListarEleccionesQuery query) {
        return elecciones.listar(query.pagina()).convertir(ListarEleccionesResult::desde);
    }
}
