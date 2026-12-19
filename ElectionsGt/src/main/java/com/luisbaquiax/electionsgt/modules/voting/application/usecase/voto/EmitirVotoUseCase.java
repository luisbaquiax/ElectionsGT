package com.luisbaquiax.electionsgt.modules.voting.application.usecase.voto;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EmpadronamientoResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionControl;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IPadronLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IPapeletaRepository;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IParticipacionRepository;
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
    private final IPadronLookup padron;
    private final ICandidaturaLookup candidaturas;
    private final IParticipacionRepository participaciones;
    private final IPapeletaRepository papeletas;
    private final Clock reloj;

    /**
     * Confirma juntas la participación y la papeleta. La elección queda bloqueada en modo
     * compartido: el cierre espera a los votos en curso y los siguientes ya la ven cerrada.
     *
     * @return el momento en que se aceptó el voto
     */
    @Transactional
    public Instant ejecutar(VotoCommand voto) {
        EleccionResumen eleccion = elecciones.bloquearCompartida(voto.eleccion());
        // Va primero: un reintento responde lo mismo aunque cambie el voto o termine la jornada.
        if (participaciones.existe(eleccion.id(), voto.ciudadano()))
            throw ErroresVotacion.yaVoto();

        EmpadronamientoResumen asignado = padron.buscar(eleccion.id(), voto.ciudadano())
                .orElseThrow(ErroresVotacion::noEmpadronado);
        Instant ahora = reloj.instant();
        exigirJornada(eleccion, ahora);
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
            throw ErroresVotacion.yaVoto();
        papeletas.guardar(papeleta);
        return ahora;
    }

    private static void exigirJornada(EleccionResumen eleccion, Instant ahora) {
        if (eleccion.estado() != EstadoEleccion.ABIERTA)
            throw new ConflictException(
                    "eleccion-estado-no-permitido",
                    "La elección está en " + eleccion.estado()
                            + " y solo se vota en " + EstadoEleccion.ABIERTA + ".");
        if (!ahora.isBefore(eleccion.cierreJornada()))
            throw new ConflictException(
                    "jornada-finalizada",
                    "La jornada de votación terminó.");
    }

    private static List<Seleccion> elegir(List<VotoCommand.Opcion> opciones) {
        return opciones.stream()
                .map(opcion -> Seleccion.elegir(
                        opcion.cargo(),
                        opcion.candidaturaId(),
                        opcion.votoEnBlanco()))
                .toList();
    }
}
