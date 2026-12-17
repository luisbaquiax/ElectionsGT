package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IRevisionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Revision;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
class RevisionPersistenceAdapter implements IRevisionRepository {

    private final RevisionJpaRepository repositorio;

    @Override
    public void agregar(TipoTramite tramite, long solicitudId, Revision revision) {
        repositorio.saveAndFlush(
                RevisionPersistenceMapper.aEntidad(tramite, solicitudId, revision));
    }

    @Override
    public Map<Long, List<Revision>> buscar(TipoTramite tramite, Collection<Long> solicitudes) {
        return switch (tramite) {
            case PARTIDO -> agrupar(
                    repositorio.findByPartyIdInOrderByActedAtAscIdAsc(solicitudes),
                    RevisionJpaEntity::getPartyId);
            case CANDIDATURA -> agrupar(
                    repositorio.findByCandidacyIdInOrderByActedAtAscIdAsc(solicitudes),
                    RevisionJpaEntity::getCandidacyId);
        };
    }

    private static Map<Long, List<Revision>> agrupar(
            List<RevisionJpaEntity> entidades,
            Function<RevisionJpaEntity, Long> solicitud) {

        return entidades.stream().collect(Collectors.groupingBy(
                solicitud,
                Collectors.mapping(
                        RevisionPersistenceMapper::aDominio,
                        Collectors.toList())));
    }
}
