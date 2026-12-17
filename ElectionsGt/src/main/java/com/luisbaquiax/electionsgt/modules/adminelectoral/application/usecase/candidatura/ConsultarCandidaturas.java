package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.FiltroCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarCandidaturas {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final DetalleCandidaturas detalle;
    private final ArchivosSolicitud archivos;

    /** Consulta pública: solo aprobadas. */
    @Transactional(readOnly = true)
    public Pagina<CandidaturaDetalle> listarAprobadas(
            String codigoEleccion,
            Cargo cargo,
            String municipio,
            SolicitudPagina solicitud) {

        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        return detalle.de(candidaturas.listar(
                new FiltroCandidaturas(
                        eleccion.id(),
                        EstadoSolicitud.APROBADO,
                        null,
                        cargo,
                        municipio),
                solicitud));
    }

    /** El personal recibe todas las solicitudes; un ciudadano, solo las suyas. */
    @Transactional(readOnly = true)
    public Pagina<CandidaturaDetalle> listarSolicitudes(
            EstadoSolicitud estado,
            Cargo cargo,
            String municipio,
            Solicitante solicitante,
            SolicitudPagina solicitud) {

        Cui representante = solicitante.personal() ? null : solicitante.cui();
        return detalle.de(candidaturas.listar(
                new FiltroCandidaturas(null, estado, representante, cargo, municipio),
                solicitud));
    }

    @Transactional(readOnly = true)
    public CandidaturaDetalle obtener(long id, Solicitante solicitante) {
        return detalle.de(autorizada(id, solicitante));
    }

    public ArchivoContenido abrirFotografia(long id, Solicitante solicitante) {
        return archivos.abrir(autorizada(id, solicitante).fotografiaId());
    }

    public ArchivoContenido abrirDocumento(long id, Solicitante solicitante) {
        return archivos.abrir(autorizada(id, solicitante).documentoId());
    }

    private Candidatura autorizada(long id, Solicitante solicitante) {
        Candidatura candidatura = candidaturas.buscar(id).orElseThrow(NoEncontrado::candidatura);
        Partido partido = partidos.buscar(candidatura.partidoId())
                .orElseThrow(NoEncontrado::partido);
        solicitante.exigirAcceso(partido.representante());
        return candidatura;
    }
}
