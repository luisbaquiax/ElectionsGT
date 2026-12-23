package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.usecases.empadronar.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.validators.ValidadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;

/** Empadrona al ciudadano en su municipio de residencia y le asigna una mesa. */
@Service
@RequiredArgsConstructor
public class EmpadronarUseCase {

    private final IEleccionRepository elecciones;
    private final EmpadronarValidator validator;
    private final ValidadorCiudadano validadorCiudadano;
    private final EmpadronarTransaccion transaccion;
    private final Clock reloj;

    /** Sin @Transactional a propósito: consulta RENAP antes de escribir (ADR 0004). */
    public EmpadronarResult ejecutar(EmpadronarCommand command) {
        Eleccion eleccion = elecciones.buscar(command.eleccion())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validar(eleccion, command.ciudadano());
        CiudadanoResumen verificado = validadorCiudadano.validar(
                command.ciudadano(),
                eleccion.calendario().inicioJornada());
        return transaccion.registrar(command, verificado, reloj.instant());
    }
}
