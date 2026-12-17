package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

interface RevisionJpaRepository extends JpaRepository<RevisionJpaEntity, Long> {

    List<RevisionJpaEntity> findByPartyIdInOrderByActedAtAscIdAsc(Collection<Long> ids);

    List<RevisionJpaEntity> findByCandidacyIdInOrderByActedAtAscIdAsc(Collection<Long> ids);
}
