package com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.entities.UsuarioJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, Long> {

    boolean existsByUsername(String username);

    Optional<UsuarioJpaEntity> findByUsername(String username);

    Optional<UsuarioJpaEntity> findByCui(String cui);
}
