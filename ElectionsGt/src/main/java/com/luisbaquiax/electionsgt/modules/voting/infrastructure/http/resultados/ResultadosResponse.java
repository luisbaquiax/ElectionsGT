package com.luisbaquiax.electionsgt.modules.voting.infrastructure.http.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import com.luisbaquiax.electionsgt.modules.shared.HoraGuatemala;
import com.luisbaquiax.electionsgt.modules.voting.application.Paginacion;
import com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados.ResultadosPublicados;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Nivel;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/** {@code definitivosEn} es nulo mientras los resultados son preliminares. */
record ResultadosResponse(
        String eleccion,
        String nombre,
        EstadoPublicacion estado,
        OffsetDateTime preliminaresEn,
        OffsetDateTime definitivosEn,
        Pagina<AmbitoResponse> ambitos) {

    /** Los porcentajes se calculan sobre {@code papeletas}, que incluye los votos en blanco. */
    record AmbitoResponse(
            Cargo cargo,
            Nivel nivel,
            String departamento,
            String municipio,
            long papeletas,
            List<CandidaturaResponse> candidaturas,
            long votosEnBlanco,
            BigDecimal porcentajeEnBlanco) {

        static AmbitoResponse desde(ResultadoAmbito ambito) {
            return new AmbitoResponse(
                    ambito.cargo(),
                    ambito.nivel(),
                    ambito.departamento(),
                    ambito.municipio(),
                    ambito.papeletas(),
                    ambito.candidaturas().stream()
                            .map(opcion -> CandidaturaResponse.desde(
                                    opcion.candidatura(),
                                    opcion.votos(),
                                    ambito.porcentaje(opcion.votos())))
                            .toList(),
                    ambito.enBlanco(),
                    ambito.porcentaje(ambito.enBlanco()));
        }
    }

    record CandidaturaResponse(
            long candidaturaId,
            String nombre,
            String partido,
            String siglas,
            long votos,
            BigDecimal porcentaje) {

        static CandidaturaResponse desde(
                CandidaturaResumen candidatura,
                long votos,
                BigDecimal porcentaje) {

            return new CandidaturaResponse(
                    candidatura.id(),
                    candidatura.nombre(),
                    candidatura.partido(),
                    candidatura.siglas(),
                    votos,
                    porcentaje);
        }
    }

    static ResultadosResponse desde(ResultadosPublicados resultados, SolicitudPagina solicitud) {
        Publicacion publicacion = resultados.publicacion();
        return new ResultadosResponse(
                resultados.eleccion().codigo(),
                resultados.eleccion().nombre(),
                publicacion.estado(),
                HoraGuatemala.desde(publicacion.preliminarEn()),
                publicacion.definitivaEn() == null
                        ? null
                        : HoraGuatemala.desde(publicacion.definitivaEn()),
                Paginacion.cortar(resultados.ambitos(), solicitud)
                        .convertir(AmbitoResponse::desde));
    }
}
