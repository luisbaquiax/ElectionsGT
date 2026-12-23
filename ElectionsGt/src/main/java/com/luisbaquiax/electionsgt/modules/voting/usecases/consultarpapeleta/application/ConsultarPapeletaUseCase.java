package com.luisbaquiax.electionsgt.modules.voting.usecases.consultarpapeleta.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.NotRegisteredToVoteException;
import com.luisbaquiax.electionsgt.modules.voting.usecases.helpers.BuscadorEleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarPapeletaUseCase {

    private final BuscadorEleccion elecciones;
    private final IPadronLookup padron;
    private final ICandidaturaLookup candidaturas;
    private final IParticipacionRepository participaciones;

    /** No depende del estado: quien está empadronado ya tiene la papeleta congelada. */
    @Transactional(readOnly = true)
    public ConsultarPapeletaResult ejecutar(ConsultarPapeletaQuery query) {
        EleccionResumen eleccion = elecciones.buscar(query.eleccion());
        EmpadronamientoResumen asignado = padron.buscar(eleccion.id(), query.ciudadano())
                .orElseThrow(NotRegisteredToVoteException::new);
        return new ConsultarPapeletaResult(
                eleccion.codigo(),
                asignado.municipio(),
                participaciones.existe(eleccion.id(), query.ciudadano()),
                candidaturas.listarPapeleta(eleccion.id(), asignado.municipio()));
    }
}
