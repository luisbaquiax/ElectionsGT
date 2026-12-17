package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

import com.luisbaquiax.electionsgt.modules.shared.Cui;

import java.util.List;
import java.util.Optional;

public interface IPadronLookup {

    /** Vacío significa que el ciudadano no está empadronado en la elección. */
    Optional<EmpadronamientoResumen> buscar(long eleccionId, Cui ciudadano);

    /**
     * Un elemento por municipio con centros, aunque no tenga empadronados. Los totales por
     * departamento y país son la suma de estos.
     */
    List<EmpadronadosMunicipio> contarPorMunicipio(long eleccionId);
}
