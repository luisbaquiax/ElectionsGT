package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out;

import java.util.Set;

/** Lecturas de candidaturas que necesitan la elección y sus centros. */
public interface ICandidaturaConsulta {

    boolean hayPresidencialAprobada(long eleccionId);

    Set<String> municipiosConAlcaldiaAprobada(long eleccionId);

    /** Activa significa no rechazada. */
    boolean hayAlcaldiaActiva(long eleccionId, String municipio);
}
