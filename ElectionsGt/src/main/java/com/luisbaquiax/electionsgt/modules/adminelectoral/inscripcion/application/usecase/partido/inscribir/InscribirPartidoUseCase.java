package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.inscribir;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.PartidoEnviado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.DatosPartidoCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.DetallePartidos;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.partido.ReglasPartido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.PartidoDetalle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class InscribirPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ReglasPartido reglas;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetallePartidos detalle;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** Los archivos se suben antes de la transacción, que repite las comprobaciones. */
    public PartidoDetalle ejecutar(
            String codigoEleccion,
            DatosPartidoCommand datos,
            Solicitante solicitante) {

        comprobar(elecciones.buscar(codigoEleccion), datos, solicitante);
        return archivos.subirYEjecutar(
                datos.logotipo(),
                datos.documentacion(),
                solicitante.usuarioId(),
                (logotipoId, documentacionId) -> transaccion.execute(estado -> inscribir(
                        comprobar(
                                elecciones.bloquearCompartida(codigoEleccion),
                                datos,
                                solicitante),
                        datos,
                        solicitante,
                        logotipoId,
                        documentacionId)));
    }

    private Eleccion comprobar(
            Optional<Eleccion> encontrada,
            DatosPartidoCommand datos,
            Solicitante solicitante) {

        Eleccion eleccion = encontrada.orElseThrow(NoEncontrado::eleccion);
        eleccion.exigirInscripcionPartidos(reloj.instant());
        reglas.exigirUnico(eleccion.id(), null, datos, solicitante.cui());
        return eleccion;
    }

    private PartidoDetalle inscribir(
            Eleccion eleccion,
            DatosPartidoCommand datos,
            Solicitante solicitante,
            long logotipoId,
            long documentacionId) {

        Instant ahora = reloj.instant();
        Partido partido = partidos.guardar(new Partido(
                null,
                eleccion.id(),
                datos.nombre(),
                datos.siglas(),
                datos.telefono(),
                solicitante.cui(),
                logotipoId,
                documentacionId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora));
        registro.registrarEnvio(
                new PartidoEnviado(
                        partido.id(),
                        partido.nombre(),
                        partido.siglas(),
                        partido.representante(),
                        null,
                        ahora),
                solicitante.usuarioId());
        return detalle.de(partido);
    }
}
