package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.CentroJpaEntity;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;

/** Fila de la consulta que une el padrón con su mesa y su centro. */
public record EmpadronamientoFila(
        EmpadronamientoJpaEntity empadronamiento,
        CentroJpaEntity centro,
        String mesa) {
}
