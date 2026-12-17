package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

/** Fila de la consulta que une el padrón con su mesa y su centro. */
record EmpadronamientoFila(
        EmpadronamientoJpaEntity empadronamiento,
        CentroJpaEntity centro,
        String mesa) {
}
