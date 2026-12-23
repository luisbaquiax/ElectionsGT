package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.validators.ReglaMunicipioExistente;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** El municipio se valida en RENAP; el estado de la elección, dentro de la transacción. */
@Component
@RequiredArgsConstructor
public class CrearCentroValidator {

    private final ReglaMunicipioExistente municipioExistente;

    public void validar(CrearCentroCommand command) {
        municipioExistente.validar(command.departamento(), command.municipio());
    }
}
