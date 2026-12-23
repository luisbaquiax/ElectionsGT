package com.luisbaquiax.electionsgt.modules.voting.usecases.publicarresultados.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.ScrutinyNotAvailableException;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.BuscadorEleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class PublicarResultadosUseCase {

    private final BuscadorEleccion elecciones;
    private final IEleccionControl control;
    private final IResultadoRepository resultados;
    private final Clock reloj;

    /** Publicar los definitivos lleva la elección a PUBLICADA en la misma transacción. */
    @Transactional
    public PublicarResultadosResult ejecutar(PublicarResultadosCommand command) {
        EleccionResumen eleccion = elecciones.buscar(command.eleccion());
        Publicacion nueva = resultados.bloquear(eleccion.id())
                .orElseThrow(ScrutinyNotAvailableException::new)
                .publicar(command.destino(), reloj.instant());
        resultados.actualizar(nueva);
        if (command.destino() == EstadoPublicacion.DEFINITIVO)
            control.marcarPublicada(eleccion.id());
        return PublicarResultadosResult.desde(command.eleccion(), nueva);
    }
}
