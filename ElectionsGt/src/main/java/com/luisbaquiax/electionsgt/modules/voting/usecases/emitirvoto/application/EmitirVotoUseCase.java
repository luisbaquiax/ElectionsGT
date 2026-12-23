package com.luisbaquiax.electionsgt.modules.voting.usecases.emitirvoto.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.exceptions.AlreadyVotedException;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Papeleta;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Participacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Seleccion;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmitirVotoUseCase {

    private final IEleccionControl elecciones;
    private final ICandidaturaLookup candidaturas;
    private final IParticipacionRepository participaciones;
    private final IPapeletaRepository papeletas;
    private final EmitirVotoValidator validator;
    private final Clock reloj;

    /**
     * Confirma juntas la participación y la papeleta. La elección queda bloqueada en modo
     * compartido: el cierre espera a los votos en curso y los siguientes ya la ven cerrada.
     */
    @Transactional
    public EmitirVotoResult ejecutar(EmitirVotoCommand voto) {
        EleccionResumen eleccion = elecciones.bloquearCompartida(voto.eleccion());
        validator.validarQueNoHayaVotado(eleccion, voto.ciudadano());
        EmpadronamientoResumen asignado = validator.validarEmpadronado(
                eleccion,
                voto.ciudadano());
        Instant ahora = reloj.instant();
        validator.validarJornada(eleccion, ahora);
        Papeleta papeleta = Papeleta.emitir(
                eleccion.id(),
                asignado.municipio(),
                elegir(voto.opciones()),
                candidaturas.listarPapeleta(eleccion.id(), asignado.municipio()));
        Participacion participacion = new Participacion(
                eleccion.id(),
                voto.ciudadano(),
                asignado.mesaId(),
                ahora);
        if (!participaciones.registrar(participacion))
            throw new AlreadyVotedException();
        papeletas.guardar(papeleta);
        return new EmitirVotoResult(voto.eleccion(), ahora);
    }

    private static List<Seleccion> elegir(List<EmitirVotoCommand.Opcion> opciones) {
        return opciones.stream()
                .map(opcion -> Seleccion.elegir(
                        opcion.cargo(),
                        opcion.candidaturaId(),
                        opcion.votoEnBlanco()))
                .toList();
    }
}
