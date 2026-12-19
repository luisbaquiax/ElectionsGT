package com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Calendario;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;

@Service
@RequiredArgsConstructor
class EleccionApi implements IEleccionLookup, IEleccionControl {

    private final IEleccionRepository elecciones;
    private final Clock reloj;

    @Override
    public Optional<EleccionResumen> buscar(String codigo) {
        return elecciones.buscar(codigo).map(EleccionApi::resumir);
    }

    @Override
    public Optional<EleccionResumen> buscarPorId(long id) {
        return elecciones.buscarPorId(id).map(EleccionApi::resumir);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public EleccionResumen bloquearCompartida(String codigo) {
        return elecciones.bloquearCompartida(codigo)
                .map(EleccionApi::resumir)
                .orElseThrow(NoEncontrado::eleccion);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void marcarPublicada(long id) {
        Eleccion eleccion = elecciones.bloquearPorId(id).orElseThrow(NoEncontrado::eleccion);
        elecciones.guardar(eleccion.cambiarA(EstadoEleccion.PUBLICADA, reloj.instant()));
    }

    private static EleccionResumen resumir(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new EleccionResumen(
                eleccion.id(),
                eleccion.codigo(),
                eleccion.nombre(),
                eleccion.estado(),
                calendario.limitePartidos(),
                calendario.limiteCandidaturas(),
                calendario.limiteEmpadronamiento(),
                calendario.inicioJornada(),
                calendario.cierreJornada());
    }
}
