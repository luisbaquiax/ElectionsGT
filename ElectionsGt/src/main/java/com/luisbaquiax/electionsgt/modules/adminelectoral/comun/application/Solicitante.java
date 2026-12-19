package com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ForbiddenException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

/**
 * Quien hace la petición, según su token.
 *
 * @param cui      nulo en el personal electoral
 * @param personal es revisor o administrador
 */
public record Solicitante(long usuarioId, Cui cui, boolean personal) {

    /** El personal ve todas las solicitudes; un ciudadano, solo las que representa. */
    public void exigirAcceso(Cui representante) {
        if (!personal)
            exigirPropia(representante);
    }

    public void exigirPropia(Cui representante) {
        if (!representante.equals(cui))
            throw new ForbiddenException(
                    "solicitud-ajena",
                    "La solicitud pertenece a otro representante.");
    }
}
