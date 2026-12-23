package com.luisbaquiax.electionsgt.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.AlreadyVotedException;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.ElectionStateNotAllowedException;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.NotRegisteredToVoteException;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.VotingClosedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Reglas del voto, en el orden en que se aplican. La primera va antes que todas: un reintento
 * responde lo mismo aunque cambie el voto o termine la jornada.
 */
@Component
@RequiredArgsConstructor
public class EmitirVotoValidator {

    private final IPadronLookup padron;
    private final IParticipacionRepository participaciones;

    public void validarQueNoHayaVotado(EleccionResumen eleccion, Cui ciudadano) {
        if (participaciones.existe(eleccion.id(), ciudadano))
            throw new AlreadyVotedException();
    }

    public EmpadronamientoResumen validarEmpadronado(
            EleccionResumen eleccion,
            Cui ciudadano) {

        return padron.buscar(eleccion.id(), ciudadano)
                .orElseThrow(NotRegisteredToVoteException::new);
    }

    public void validarJornada(EleccionResumen eleccion, Instant ahora) {
        if (eleccion.estado() != EstadoEleccion.ABIERTA)
            throw new ElectionStateNotAllowedException(eleccion.estado());
        if (!ahora.isBefore(eleccion.cierreJornada()))
            throw new VotingClosedException();
    }
}
