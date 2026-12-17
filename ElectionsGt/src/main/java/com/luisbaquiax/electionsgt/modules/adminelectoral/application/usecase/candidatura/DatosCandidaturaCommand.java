package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.ArchivoSubido;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

/**
 * Al corregir, un archivo nulo conserva el actual.
 *
 * @param municipio nulo en PRESIDENCIA
 */
public record DatosCandidaturaCommand(
        Cui ciudadano,
        Cargo cargo,
        String municipio,
        ArchivoSubido fotografia,
        ArchivoSubido documento) {
}
