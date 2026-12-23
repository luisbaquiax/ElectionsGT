package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.port.out.IPadronRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.exceptions.AlreadyRegisteredToVoteException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;

/** Reglas que se comprueban antes de consultar RENAP y otra vez dentro de la transacción. */
@Component
@RequiredArgsConstructor
public class EmpadronarValidator {

    private final IPadronRepository padron;
    private final Clock reloj;

    public void validar(Eleccion eleccion, Cui ciudadano) {
        eleccion.exigirEmpadronamiento(reloj.instant());
        if (padron.existe(eleccion.id(), ciudadano))
            throw new AlreadyRegisteredToVoteException();
    }
}
