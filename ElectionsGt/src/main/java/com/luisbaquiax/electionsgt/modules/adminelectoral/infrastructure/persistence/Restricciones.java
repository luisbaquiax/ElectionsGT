package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

final class Restricciones {

    private Restricciones() {
    }

    /** Nombre de la restricción incumplida, o una cadena vacía si no se conoce. */
    static String incumplida(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException restriccion
                && restriccion.getConstraintName() != null
                ? restriccion.getConstraintName()
                : "";
    }
}
