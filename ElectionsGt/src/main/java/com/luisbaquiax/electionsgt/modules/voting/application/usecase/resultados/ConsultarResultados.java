package com.luisbaquiax.electionsgt.modules.voting.application.usecase.resultados;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EleccionResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.IEleccionLookup;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.NotFoundException;
import com.luisbaquiax.electionsgt.modules.voting.application.ErroresVotacion;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.FiltroResultados;
import com.luisbaquiax.electionsgt.modules.voting.application.port.out.IResultadoRepository;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Conteo;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.EstadoPublicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.Publicacion;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito;
import com.luisbaquiax.electionsgt.modules.voting.domain.models.ResultadoAmbito.VotosCandidatura;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Resultados visibles para cualquier persona. */
@Service
@RequiredArgsConstructor
public class ConsultarResultados {

    private final IEleccionLookup elecciones;
    private final ICandidaturaLookup candidaturas;
    private final IResultadoRepository resultados;

    /** Preliminares o definitivos. */
    @Transactional(readOnly = true)
    public ResultadosPublicados publicados(String codigoEleccion, FiltroResultados filtro) {
        EleccionResumen eleccion = elecciones.buscar(codigoEleccion)
                .orElseThrow(ErroresVotacion::eleccionNoEncontrada);
        Publicacion publicacion = resultados.buscar(eleccion.id())
                .filter(actual -> actual.estado() != EstadoPublicacion.SIN_PUBLICAR)
                .orElseThrow(() -> new NotFoundException(
                        "resultados-no-publicados",
                        "Los resultados aún no se publican."));
        return new ResultadosPublicados(
                eleccion,
                publicacion,
                agrupar(
                        resultados.listar(eleccion.id(), filtro),
                        candidaturas.listarAprobadas(eleccion.id())));
    }

    /** Solo los definitivos se exportan. */
    @Transactional(readOnly = true)
    public ResultadosPublicados definitivos(String codigoEleccion, FiltroResultados filtro) {
        ResultadosPublicados publicados = publicados(codigoEleccion, filtro);
        if (publicados.publicacion().estado() != EstadoPublicacion.DEFINITIVO)
            throw new ConflictException(
                    "pdf-no-disponible",
                    "El PDF está disponible cuando los resultados son definitivos.");
        return publicados;
    }

    private static List<ResultadoAmbito> agrupar(
            List<Conteo> conteos,
            List<CandidaturaResumen> aprobadas) {

        Map<Long, CandidaturaResumen> porId = aprobadas.stream()
                .collect(Collectors.toMap(CandidaturaResumen::id, Function.identity()));
        Map<List<Object>, List<Conteo>> ambitos = new LinkedHashMap<>();
        for (Conteo conteo : conteos)
            ambitos.computeIfAbsent(clave(conteo), clave -> new ArrayList<>()).add(conteo);
        return ambitos.values().stream()
                .map(filas -> resumir(filas, porId))
                .toList();
    }

    /** Los territorios que no aplican quedan vacíos, porque una lista inmutable no los admite. */
    private static List<Object> clave(Conteo conteo) {
        return List.of(
                conteo.cargo(),
                conteo.nivel(),
                conteo.departamento() == null ? "" : conteo.departamento(),
                conteo.municipio() == null ? "" : conteo.municipio());
    }

    private static ResultadoAmbito resumir(
            List<Conteo> filas,
            Map<Long, CandidaturaResumen> porId) {

        Conteo ambito = filas.getFirst();
        return new ResultadoAmbito(
                ambito.cargo(),
                ambito.nivel(),
                ambito.departamento(),
                ambito.municipio(),
                filas.stream()
                        .filter(fila -> fila.candidaturaId() != null)
                        .map(fila -> new VotosCandidatura(
                                porId.get(fila.candidaturaId()),
                                fila.votos()))
                        .toList(),
                filas.stream()
                        .filter(fila -> fila.candidaturaId() == null)
                        .mapToLong(Conteo::votos)
                        .sum());
    }
}
