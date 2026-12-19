package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.corregir;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.events.CandidaturaEnviada;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.comun.application.VerificadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.eleccion.domain.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.DatosCandidaturaCommand;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.DetalleCandidaturas;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.candidatura.ReglasCandidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.FlujoRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.Partido;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;

/** Corrige y reenvía una candidatura observada. */
@Service
@RequiredArgsConstructor
public class CorregirCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final IPartidoRepository partidos;
    private final ICandidaturaRepository candidaturas;
    private final ReglasCandidatura reglas;
    private final VerificadorCiudadano verificador;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** Los archivos sustituidos se eliminan solo después de confirmar. */
    public CandidaturaDetalle ejecutar(
            long id,
            long version,
            DatosCandidaturaCommand datos,
            Solicitante solicitante) {

        ReglasCandidatura.exigirMunicipio(datos);
        Candidatura anterior = buscar(id);
        // El partido ya está aprobado, que es un estado final: no cambia entre comprobaciones.
        Partido partido = partidos.buscar(anterior.partidoId())
                .orElseThrow(NoEncontrado::partido);
        solicitante.exigirPropia(partido.representante());
        Eleccion eleccion = elecciones.buscarPorId(anterior.eleccionId())
                .orElseThrow(NoEncontrado::eleccion);
        comprobar(anterior, eleccion, partido, version, datos);
        CiudadanoResumen candidato = verificador.verificar(
                datos.ciudadano(),
                eleccion.calendario().inicioJornada());

        CandidaturaDetalle corregida = archivos.subirYEjecutar(
                datos.fotografia(),
                datos.documento(),
                solicitante.usuarioId(),
                (fotografiaId, documentoId) -> transaccion.execute(estado -> {
                    Eleccion bloqueada = elecciones.bloquearCompartidaPorId(eleccion.id())
                            .orElseThrow(NoEncontrado::eleccion);
                    Candidatura actual = buscar(id);
                    comprobar(actual, bloqueada, partido, version, datos);
                    return corregir(
                            actual,
                            candidato,
                            datos,
                            solicitante,
                            fotografiaId,
                            documentoId);
                }));

        archivos.eliminarSiCambio(
                anterior.fotografiaId(), corregida.candidatura().fotografiaId());
        archivos.eliminarSiCambio(
                anterior.documentoId(), corregida.candidatura().documentoId());
        return corregida;
    }

    private Candidatura buscar(long id) {
        return candidaturas.buscar(id).orElseThrow(NoEncontrado::candidatura);
    }

    private void comprobar(
            Candidatura candidatura,
            Eleccion eleccion,
            Partido partido,
            long version,
            DatosCandidaturaCommand datos) {

        eleccion.exigirInscripcionCandidaturas(reloj.instant());
        FlujoRevision.exigirEditable(candidatura.estado());
        FlujoRevision.exigirVersion(candidatura.version(), version);
        reglas.exigirPermitida(partido, candidatura.id(), datos);
    }

    private CandidaturaDetalle corregir(
            Candidatura actual,
            CiudadanoResumen candidato,
            DatosCandidaturaCommand datos,
            Solicitante solicitante,
            Long fotografiaId,
            Long documentoId) {

        Instant ahora = reloj.instant();
        Candidatura corregida = candidaturas.guardar(actual.corregir(
                datos.ciudadano(),
                candidato.nombres() + " " + candidato.apellidos(),
                datos.cargo(),
                datos.municipio(),
                fotografiaId == null ? actual.fotografiaId() : fotografiaId,
                documentoId == null ? actual.documentoId() : documentoId,
                ahora));
        registro.registrarEnvio(
                new CandidaturaEnviada(
                        corregida.id(),
                        corregida.nombre(),
                        corregida.cargo(),
                        corregida.municipio(),
                        solicitante.cui(),
                        actual.estado(),
                        ahora),
                solicitante.usuarioId());
        return detalle.de(corregida);
    }
}
