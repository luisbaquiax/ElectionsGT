package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.revisar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.DetalleCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RevisionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.FlujoRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RevisarCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final Clock reloj;

    /** Aprobar hace pública la fotografía en la misma transacción. */
    @Transactional
    public CandidaturaDetalle ejecutar(long id, RevisionCommand revision, Solicitante revisor) {
        FlujoRevision.exigirMotivo(revision.estado(), revision.motivo());
        Candidatura candidatura = candidaturas.buscar(id).orElseThrow(NoEncontrado::candidatura);
        elecciones.bloquearCompartidaPorId(candidatura.eleccionId())
                .orElseThrow(NoEncontrado::eleccion)
                .exigirConfiguracion();

        Instant ahora = reloj.instant();
        Candidatura revisada = candidatura.revisar(revision.estado(), ahora);
        FlujoRevision.exigirVersion(candidatura.version(), revision.version());
        revisada = candidaturas.guardar(revisada);
        if (revisada.estado() == EstadoSolicitud.APROBADO)
            archivos.publicar(revisada.fotografiaId());
        Partido partido = partidos.buscar(revisada.partidoId())
                .orElseThrow(NoEncontrado::partido);
        registro.registrarResolucion(
                new SolicitudRevisada(
                        TipoTramite.CANDIDATURA,
                        revisada.id(),
                        revisada.nombre(),
                        partido.representante(),
                        revisada.estado(),
                        revision.motivo(),
                        ahora),
                revisor.usuarioId());
        return detalle.de(revisada);
    }
}
