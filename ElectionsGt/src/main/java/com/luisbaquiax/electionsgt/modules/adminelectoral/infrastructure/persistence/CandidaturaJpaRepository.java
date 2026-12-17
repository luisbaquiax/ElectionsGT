package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

interface CandidaturaJpaRepository
        extends JpaRepository<CandidaturaJpaEntity, Long>,
        JpaSpecificationExecutor<CandidaturaJpaEntity> {

    Optional<CandidaturaJpaEntity> findByElectionIdAndCitizenCuiAndStatusNot(
            long electionId,
            String citizenCui,
            EstadoSolicitud status);

    Optional<CandidaturaJpaEntity> findByPartyIdAndPositionAndStatusNot(
            long partyId,
            Cargo position,
            EstadoSolicitud status);

    Optional<CandidaturaJpaEntity> findByPartyIdAndPositionAndMunicipalityCodeAndStatusNot(
            long partyId,
            Cargo position,
            String municipalityCode,
            EstadoSolicitud status);

    @Query("""
            select c from CandidaturaJpaEntity c
            where c.electionId = :eleccion and c.status = EstadoSolicitud.APROBADO
              and (c.position = Cargo.PRESIDENCIA or c.municipalityCode = :municipio)
            order by c.position desc, c.id
            """)
    List<CandidaturaJpaEntity> listarPapeleta(
            @Param("eleccion") long eleccion,
            @Param("municipio") String municipio);

    List<CandidaturaJpaEntity> findByElectionIdAndStatusOrderById(
            long electionId,
            EstadoSolicitud status);
}
