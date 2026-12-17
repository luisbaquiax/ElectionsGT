package com.luisbaquiax.electionsgt.modules.voting.application;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ForbiddenException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;

/** Errores comunes a los casos de uso del módulo. */
public final class ErroresVotacion {

    private ErroresVotacion() {
    }

    public static NotFoundException eleccionNoEncontrada() {
        return new NotFoundException("eleccion-no-encontrada", "La elección no existe.");
    }

    public static ForbiddenException noEmpadronado() {
        return new ForbiddenException("no-empadronado", "No está empadronado en la elección.");
    }

    public static ConflictException yaVoto() {
        return new ConflictException("ya-voto", "Ya emitió su voto en la elección.");
    }

    public static ConflictException escrutinioNoDisponible() {
        return new ConflictException(
                "escrutinio-no-disponible",
                "El escrutinio está disponible después de cerrar la elección.");
    }
}
