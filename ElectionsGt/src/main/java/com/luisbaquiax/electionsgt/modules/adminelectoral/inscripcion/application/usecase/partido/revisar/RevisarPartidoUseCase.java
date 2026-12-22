package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.revisar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.SolicitudRevisada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.DetallePartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RevisionCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.FlujoRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.PartidoDetalle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RevisarPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetallePartidos detalle;
    private final Clock reloj;

    /** Aprobar hace público el logotipo en la misma transacción. */
    @Transactional
    public PartidoDetalle ejecutar(long id, RevisionCommand revision, Solicitante revisor) {
        FlujoRevision.exigirMotivo(revision.estado(), revision.motivo());
        Partido partido = partidos.buscar(id).orElseThrow(NoEncontrado::partido);
        elecciones.bloquearCompartidaPorId(partido.eleccionId())
                .orElseThrow(NoEncontrado::eleccion)
                .exigirConfiguracion();

        Instant ahora = reloj.instant();
        Partido revisado = partido.revisar(revision.estado(), ahora);
        FlujoRevision.exigirVersion(partido.version(), revision.version());
        revisado = partidos.guardar(revisado);
        if (revisado.estado() == EstadoSolicitud.APROBADO)
            archivos.publicar(revisado.logotipoId());
        registro.registrarResolucion(
                new SolicitudRevisada(
                        TipoTramite.PARTIDO,
                        revisado.id(),
                        revisado.nombre(),
                        revisado.representante(),
                        revisado.estado(),
                        revision.motivo(),
                        ahora),
                revisor.usuarioId());
        return detalle.de(revisado);
    }
}
