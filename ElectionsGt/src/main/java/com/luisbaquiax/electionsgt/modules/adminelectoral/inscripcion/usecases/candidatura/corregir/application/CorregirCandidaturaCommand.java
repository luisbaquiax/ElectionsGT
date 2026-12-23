package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

/**
 * Datos para corregir una candidatura observada.
 *
 * @param version    versión que consultó el representante
 * @param municipio  nulo en PRESIDENCIA
 * @param fotografia nulo para conservar la actual
 * @param documento  nulo para conservar el actual
 */
public record CorregirCandidaturaCommand(
        long candidaturaId,
        long version,
        Cui ciudadano,
        Cargo cargo,
        String municipio,
        ArchivoSubido fotografia,
        ArchivoSubido documento,
        Solicitante solicitante) {
}
