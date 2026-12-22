package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.CentroJpaEntity;

/** Fila de la consulta que suma las mesas de cada centro. */
public record CentroOcupacionFila(
        CentroJpaEntity centro,
        long mesas,
        long capacidad,
        long ocupados) {

}
