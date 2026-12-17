package com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models;

/** La capacidad del centro es la suma de sus mesas; no se guarda. */
public record CentroConOcupacion(Centro centro, long mesas, long capacidad, long ocupados) {
}
