package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.partido;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.FlujoRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.PartidoDetalle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/** Corrige y reenvía un partido observado. */
@Service
@RequiredArgsConstructor
public class CorregirPartidoUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ReglasPartido reglas;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetallePartidos detalle;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** Los archivos sustituidos se eliminan solo después de confirmar. */
    public PartidoDetalle ejecutar(
            long id,
            long version,
            DatosPartidoCommand datos,
            Solicitante solicitante) {

        Partido anterior = buscar(id);
        solicitante.exigirPropia(anterior.representante());
        comprobar(anterior, elecciones.buscarPorId(anterior.eleccionId()), version, datos);

        PartidoDetalle corregido = archivos.subirYEjecutar(
                datos.logotipo(),
                datos.documentacion(),
                solicitante.usuarioId(),
                (logotipoId, documentacionId) -> transaccion.execute(estado -> {
                    Optional<Eleccion> eleccion =
                            elecciones.bloquearCompartidaPorId(anterior.eleccionId());
                    Partido actual = buscar(id);
                    comprobar(actual, eleccion, version, datos);
                    return corregir(actual, datos, solicitante, logotipoId, documentacionId);
                }));

        archivos.eliminarSiCambio(anterior.logotipoId(), corregido.partido().logotipoId());
        archivos.eliminarSiCambio(
                anterior.documentacionId(), corregido.partido().documentacionId());
        return corregido;
    }

    private Partido buscar(long id) {
        return partidos.buscar(id).orElseThrow(NoEncontrado::partido);
    }

    private void comprobar(
            Partido partido,
            Optional<Eleccion> eleccion,
            long version,
            DatosPartidoCommand datos) {

        eleccion.orElseThrow(NoEncontrado::eleccion).exigirInscripcionPartidos(reloj.instant());
        FlujoRevision.exigirEditable(partido.estado());
        FlujoRevision.exigirVersion(partido.version(), version);
        reglas.exigirUnico(partido.eleccionId(), partido.id(), datos, partido.representante());
    }

    private PartidoDetalle corregir(
            Partido actual,
            DatosPartidoCommand datos,
            Solicitante solicitante,
            Long logotipoId,
            Long documentacionId) {

        Instant ahora = reloj.instant();
        Partido corregido = partidos.guardar(actual.corregir(
                datos.nombre(),
                datos.siglas(),
                datos.telefono(),
                logotipoId == null ? actual.logotipoId() : logotipoId,
                documentacionId == null ? actual.documentacionId() : documentacionId,
                ahora));
        registro.registrarEnvio(
                TipoTramite.PARTIDO,
                corregido.id(),
                actual.estado(),
                solicitante.usuarioId(),
                ahora);
        return detalle.de(corregido);
    }
}
