package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Partido;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

final class PartidoPersistenceMapper {

    private PartidoPersistenceMapper() {
    }

    static PartidoJpaEntity aEntidad(Partido partido) {
        return new PartidoJpaEntity(
                partido.id(),
                partido.eleccionId(),
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante().valor(),
                partido.logotipoId(),
                partido.documentacionId(),
                partido.estado(),
                partido.version(),
                partido.creadoEn(),
                partido.actualizadoEn());
    }

    static Partido aDominio(PartidoJpaEntity entidad) {
        return new Partido(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getName(),
                entidad.getAcronym(),
                entidad.getPhone(),
                new Cui(entidad.getRepresentativeCui()),
                entidad.getLogoFileId(),
                entidad.getDocumentationFileId(),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
