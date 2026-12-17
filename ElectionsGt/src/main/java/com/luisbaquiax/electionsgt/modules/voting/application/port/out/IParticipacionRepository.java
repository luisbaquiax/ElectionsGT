package com.luisbaquiax.electionsgt.modules.voting.application.port.out;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Participacion;

public interface IParticipacionRepository {

    boolean existe(long eleccionId, Cui ciudadano);

    long contar(long eleccionId);

    /**
     * Devuelve falso si el ciudadano ya participó. Ante votos simultáneos espera a que
     * termine el primero antes de responder.
     */
    boolean registrar(Participacion participacion);
}
