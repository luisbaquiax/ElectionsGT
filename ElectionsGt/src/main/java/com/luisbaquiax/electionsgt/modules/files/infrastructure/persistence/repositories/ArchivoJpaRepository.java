package com.luisbaquiax.electionsgt.modules.files.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.files.infrastructure.persistence.entities.ArchivoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArchivoJpaRepository extends JpaRepository<ArchivoJpaEntity, Long> {
}
