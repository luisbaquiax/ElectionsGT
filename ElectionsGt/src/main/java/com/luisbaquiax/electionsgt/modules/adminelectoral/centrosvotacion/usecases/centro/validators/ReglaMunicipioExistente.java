package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.validators;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.exceptions.InvalidMunicipalityException;
import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * El municipio existe en RENAP y pertenece al departamento.
 * Llama a RENAP: se usa fuera de transacción.
 */
@Component
@RequiredArgsConstructor
public class ReglaMunicipioExistente {

    private final ITerritorioLookup territorios;

    public void validar(String departamento, String municipio) {
        boolean valido = territorios.buscarMunicipio(municipio)
                .filter(encontrado -> encontrado.codigoDepartamento().equals(departamento))
                .isPresent();
        if (!valido)
            throw new InvalidMunicipalityException();
    }
}
