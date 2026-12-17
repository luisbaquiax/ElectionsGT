package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.Cargo;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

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
}
