package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface MesaJpaRepository extends JpaRepository<MesaJpaEntity, Long> {

    Optional<MesaJpaEntity> findByCenterIdAndCode(long centerId, String code);

    Page<MesaJpaEntity> findByCenterId(long centerId, Pageable pagina);
}
