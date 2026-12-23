package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.usecases.cambiarestado.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.EleccionCerrada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.exceptions.ElectionNotFoundException;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.models.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

/** Pasa la elección a PROGRAMADA, ABIERTA o CERRADA. */
@Service
@RequiredArgsConstructor
public class CambiarEstadoUseCase {

    private final IEleccionRepository elecciones;
    private final CambiarEstadoValidator validator;
    private final ApplicationEventPublisher eventos;
    private final Clock reloj;

    /** El bloqueo exclusivo impide cambios de estructura mientras se comprueba. */
    @Transactional
    public CambiarEstadoResult ejecutar(CambiarEstadoCommand command) {
        Eleccion actual = elecciones.bloquear(command.codigo())
                .orElseThrow(ElectionNotFoundException::new);
        validator.validarDestino(command.destino());
        Instant ahora = reloj.instant();
        Eleccion nueva = actual.cambiarA(command.destino(), ahora);
        if (command.destino() == EstadoEleccion.PROGRAMADA)
            validator.validarCompleta(actual.id());

        Eleccion guardada = elecciones.guardar(nueva);
        if (command.destino() == EstadoEleccion.CERRADA)
            eventos.publishEvent(new EleccionCerrada(guardada.id(), command.codigo(), ahora));
        return CambiarEstadoResult.desde(guardada);
    }
}
