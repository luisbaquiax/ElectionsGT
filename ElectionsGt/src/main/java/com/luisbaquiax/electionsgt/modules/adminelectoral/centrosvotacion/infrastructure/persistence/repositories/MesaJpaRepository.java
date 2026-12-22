package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.MesaJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MesaJpaRepository extends JpaRepository<MesaJpaEntity, Long> {

    Optional<MesaJpaEntity> findByCenterIdAndCode(long centerId, String code);

    Page<MesaJpaEntity> findByCenterId(long centerId, Pageable pagina);

    @Query("""
            select m.id from MesaJpaEntity m
            join CentroJpaEntity c on c.id = m.centerId
            where c.electionId = :eleccion and c.municipalityCode = :municipio
              and m.occupied < m.capacity
            order by m.capacity - m.occupied desc, m.id
            limit 1
            """)
    Optional<Long> buscarConMasLugares(
            @Param("eleccion") long eleccion,
            @Param("municipio") String municipio);

    @Modifying
    @Query("""
            update MesaJpaEntity m set m.occupied = m.occupied + 1
            where m.id = :id and m.occupied < m.capacity
            """)
    int ocuparLugar(@Param("id") long id);
}
