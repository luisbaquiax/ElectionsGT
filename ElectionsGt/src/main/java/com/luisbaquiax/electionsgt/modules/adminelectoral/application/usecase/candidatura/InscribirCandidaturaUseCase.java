package com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.candidatura;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.NoEncontrado;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.ciudadano.VerificadorCiudadano;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.ArchivosSolicitud;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.RegistroRevision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.usecase.solicitud.Solicitante;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.CandidaturaDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.renap.application.api.CiudadanoResumen;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class InscribirCandidaturaUseCase {

    private final IEleccionRepository elecciones;
    private final ICandidaturaRepository candidaturas;
    private final ReglasCandidatura reglas;
    private final VerificadorCiudadano verificador;
    private final ArchivosSolicitud archivos;
    private final RegistroRevision registro;
    private final DetalleCandidaturas detalle;
    private final TransactionTemplate transaccion;
    private final Clock reloj;

    /** Consulta RENAP y sube los archivos antes de la transacción, que repite las reglas. */
    public CandidaturaDetalle ejecutar(
            String codigoEleccion,
            DatosCandidaturaCommand datos,
            Solicitante solicitante) {

        ReglasCandidatura.exigirMunicipio(datos);
        Eleccion eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(NoEncontrado::eleccion);
        partidoPostulante(eleccion, datos, solicitante);
        CiudadanoResumen candidato = verificador.verificar(
                datos.ciudadano(),
                eleccion.calendario().inicioJornada());

        return archivos.subirYEjecutar(
                datos.fotografia(),
                datos.documento(),
                solicitante.usuarioId(),
                (fotografiaId, documentoId) -> transaccion.execute(estado -> {
                    Eleccion bloqueada = elecciones.bloquearCompartida(codigoEleccion)
                            .orElseThrow(NoEncontrado::eleccion);
                    Partido partido = partidoPostulante(bloqueada, datos, solicitante);
                    return inscribir(
                            partido,
                            candidato,
                            datos,
                            solicitante,
                            fotografiaId,
                            documentoId);
                }));
    }

    private Partido partidoPostulante(
            Eleccion eleccion,
            DatosCandidaturaCommand datos,
            Solicitante solicitante) {

        eleccion.exigirInscripcionCandidaturas(reloj.instant());
        Partido partido = reglas.partidoAprobadoDe(eleccion.id(), solicitante.cui());
        reglas.exigirPermitida(partido, null, datos);
        return partido;
    }

    private CandidaturaDetalle inscribir(
            Partido partido,
            CiudadanoResumen candidato,
            DatosCandidaturaCommand datos,
            Solicitante solicitante,
            long fotografiaId,
            long documentoId) {

        Instant ahora = reloj.instant();
        Candidatura candidatura = candidaturas.guardar(new Candidatura(
                null,
                partido.eleccionId(),
                partido.id(),
                datos.ciudadano(),
                candidato.nombres() + " " + candidato.apellidos(),
                datos.cargo(),
                datos.municipio(),
                fotografiaId,
                documentoId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora));
        registro.registrarEnvio(
                TipoTramite.CANDIDATURA,
                candidatura.id(),
                null,
                solicitante.usuarioId(),
                ahora);
        return detalle.de(candidatura);
    }
}
