package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Candidatura;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

final class CandidaturaPersistenceMapper {

    private CandidaturaPersistenceMapper() {
    }

    static CandidaturaJpaEntity aEntidad(Candidatura candidatura) {
        return new CandidaturaJpaEntity(
                candidatura.id(),
                candidatura.eleccionId(),
                candidatura.partidoId(),
                candidatura.ciudadano().valor(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.fotografiaId(),
                candidatura.documentoId(),
                candidatura.estado(),
                candidatura.version(),
                candidatura.creadaEn(),
                candidatura.actualizadaEn());
    }

    static Candidatura aDominio(CandidaturaJpaEntity entidad) {
        return new Candidatura(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getPartyId(),
                new Cui(entidad.getCitizenCui()),
                entidad.getCandidateName(),
                entidad.getPosition(),
                entidad.getMunicipalityCode(),
                entidad.getPhotoFileId(),
                entidad.getLegalDocumentFileId(),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
