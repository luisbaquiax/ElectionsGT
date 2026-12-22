package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.consultar;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.FiltroPartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.DetallePartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.PartidoDetalle;
import com.luisbaquiax.electionsgt.modules.files.application.api.ArchivoContenido;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ConsultarPartidos {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final DetallePartidos detalle;
    private final ArchivosSolicitud archivos;

    /** Consulta pública: solo aprobados. */
    @Transactional(readOnly = true)
    public Pagina<Partido> listarAprobados(String codigoEleccion, SolicitudPagina solicitud) {
        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        return partidos.listar(
                new FiltroPartidos(eleccion.id(), EstadoSolicitud.APROBADO, null),
                solicitud);
    }

    /** El personal recibe todas las solicitudes; un ciudadano, solo las suyas. */
    @Transactional(readOnly = true)
    public Pagina<PartidoDetalle> listarSolicitudes(
            EstadoSolicitud estado,
            Solicitante solicitante,
            SolicitudPagina solicitud) {

        Cui representante = solicitante.personal() ? null : solicitante.cui();
        Pagina<Partido> pagina = partidos.listar(
                new FiltroPartidos(null, estado, representante),
                solicitud);
        return new Pagina<>(
                detalle.de(pagina.contenido()),
                pagina.pagina(),
                pagina.tamano(),
                pagina.total());
    }

    @Transactional(readOnly = true)
    public PartidoDetalle obtener(long id, Solicitante solicitante) {
        return detalle.de(autorizado(id, solicitante));
    }

    public ArchivoContenido abrirLogotipo(long id, Solicitante solicitante) {
        return archivos.abrir(autorizado(id, solicitante).logotipoId());
    }

    public ArchivoContenido abrirDocumentacion(long id, Solicitante solicitante) {
        return archivos.abrir(autorizado(id, solicitante).documentacionId());
    }

    private Partido autorizado(long id, Solicitante solicitante) {
        Partido partido = partidos.buscar(id).orElseThrow(NoEncontrado::partido);
        solicitante.exigirAcceso(partido.representante());
        return partido;
    }
}
