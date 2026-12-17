package com.luisbaquiax.electionsgt.modules.voting.application.usecase.papeleta;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarPapeleta {

    private final IEleccionLookup elecciones;
    private final IPadronLookup padron;
    private final ICandidaturaLookup candidaturas;
    private final IParticipacionRepository participaciones;

    /** No depende del estado: quien está empadronado ya tiene la papeleta congelada. */
    @Transactional(readOnly = true)
    public PapeletaDisponible propia(String codigoEleccion, Cui ciudadano) {
        EleccionResumen eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(ErroresVotacion::eleccionNoEncontrada);
        EmpadronamientoResumen asignado = padron.buscar(eleccion.id(), ciudadano)
                .orElseThrow(ErroresVotacion::noEmpadronado);
        return new PapeletaDisponible(
                eleccion.codigo(),
                asignado.municipio(),
                participaciones.existe(eleccion.id(), ciudadano),
                candidaturas.listarPapeleta(eleccion.id(), asignado.municipio()));
    }
}
