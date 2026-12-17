package com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class PublicarResultadosUseCase {

    private final IEleccionLookup elecciones;
    private final IEleccionControl control;
    private final IResultadoRepository resultados;
    private final Clock reloj;

    /** Publicar los definitivos lleva la elección a PUBLICADA en la misma transacción. */
    @Transactional
    public Publicacion ejecutar(String codigoEleccion, EstadoPublicacion destino) {
        EleccionResumen eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(ErroresVotacion::eleccionNoEncontrada);
        Publicacion nueva = resultados.bloquear(eleccion.id())
                .orElseThrow(ErroresVotacion::escrutinioNoDisponible)
                .publicar(destino, reloj.instant());
        resultados.actualizar(nueva);
        if (destino == EstadoPublicacion.DEFINITIVO)
            control.marcarPublicada(eleccion.id());
        return nueva;
    }
}
