package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.usecase.centro;

import com.luisbaquiax.electionsgt.modules.renap.application.api.ITerritorioLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Puede llamar a RENAP: no debe usarse dentro de una transacción. */
@Component
@RequiredArgsConstructor
public class ValidadorMunicipio {

    private final ITerritorioLookup territorios;

    public void validar(String departamento, String municipio) {
        boolean valido = territorios.buscarMunicipio(municipio)
                .filter(encontrado -> encontrado.codigoDepartamento().equals(departamento))
                .isPresent();
        if (!valido)
            throw new BusinessRuleException(
                    "municipio-invalido",
                    "El municipio no existe o no pertenece al departamento.");
    }
}
