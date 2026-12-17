package com.luisbaquiax.electionsgt.modules.adminelectoral.application.api;

/** Municipio y mesa asignados al ciudadano para toda la elección. */
public record EmpadronamientoResumen(long id, String municipio, long mesaId) {
}
