package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.consultar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.exceptions.RegistrationNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** El centro y la mesa asignados al ciudadano. */
@Service
@RequiredArgsConstructor
public class ConsultarEmpadronamientoUseCase {

    private final IEleccionRepository elecciones;
    private final IPadronRepository padron;

    @Transactional(readOnly = true)
    public ConsultarEmpadronamientoResult ejecutar(ConsultarEmpadronamientoQuery query) {
        Eleccion eleccion = elecciones.buscar(query.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        return padron.buscar(eleccion.id(), query.ciudadano())
                .map(ConsultarEmpadronamientoResult::desde)
                .orElseThrow(RegistrationNotFoundException::new);
    }
}
