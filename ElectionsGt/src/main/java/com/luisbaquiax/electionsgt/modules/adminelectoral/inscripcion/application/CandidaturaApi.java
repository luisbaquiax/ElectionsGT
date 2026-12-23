package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.CandidaturaResumen;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.ICandidaturaLookup;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.ICandidaturaRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.application.port.out.IPartidoRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Partido;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
class CandidaturaApi implements ICandidaturaLookup {

    private final ICandidaturaRepository candidaturas;
    private final IPartidoRepository partidos;

    @Override
    public List<CandidaturaResumen> listarPapeleta(long eleccionId, String municipio) {
        return conPartido(candidaturas.listarPapeleta(eleccionId, municipio));
    }

    @Override
    public List<CandidaturaResumen> listarAprobadas(long eleccionId) {
        return conPartido(candidaturas.listarAprobadas(eleccionId));
    }

    private List<CandidaturaResumen> conPartido(List<Candidatura> aprobadas) {
        Map<Long, Partido> porId = partidos
                .buscarTodos(aprobadas.stream().map(Candidatura::partidoId).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Partido::id, Function.identity()));
        return aprobadas.stream()
                .map(candidatura -> resumir(candidatura, porId.get(candidatura.partidoId())))
                .toList();
    }

    private static CandidaturaResumen resumir(Candidatura candidatura, Partido partido) {
        return new CandidaturaResumen(
                candidatura.id(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.nombre(),
                partido.nombre(),
                partido.siglas(),
                candidatura.fotografiaId());
    }
}
