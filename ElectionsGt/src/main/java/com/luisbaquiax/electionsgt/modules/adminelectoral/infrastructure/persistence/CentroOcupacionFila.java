package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

/** Fila de la consulta que suma las mesas de cada centro. */
record CentroOcupacionFila(CentroJpaEntity centro, long mesas, long capacidad, long ocupados) {
}
