package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Crea un centro en una elección en CONFIGURACION. */
@Service
@RequiredArgsConstructor
public class CrearCentroUseCase {

    private final CrearCentroValidator validator;
    private final CrearCentroTransaccion transaccion;

    /** Sin @Transactional a propósito: validar el municipio consulta RENAP (ADR 0004). */
    public CrearCentroResult ejecutar(CrearCentroCommand command) {
        validator.validar(command);
        return transaccion.registrar(command);
    }
}
