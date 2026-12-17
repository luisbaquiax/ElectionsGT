package com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface UsuarioJpaRepository extends JpaRepository<UsuarioJpaEntity, Long> {

    boolean existsByUsername(String username);

    Optional<UsuarioJpaEntity> findByUsername(String username);

    Optional<UsuarioJpaEntity> findByCui(String cui);
}
