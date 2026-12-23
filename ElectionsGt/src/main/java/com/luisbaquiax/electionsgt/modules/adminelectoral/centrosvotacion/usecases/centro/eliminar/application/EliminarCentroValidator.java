package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioConCandidaturas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Reglas para retirar un centro. */
@Component
@RequiredArgsConstructor
public class EliminarCentroValidator {

    private final ReglaMunicipioConCandidaturas municipioConCandidaturas;

    public void validar(Centro centro) {
        municipioConCandidaturas.validarRetiro(centro);
    }
}
