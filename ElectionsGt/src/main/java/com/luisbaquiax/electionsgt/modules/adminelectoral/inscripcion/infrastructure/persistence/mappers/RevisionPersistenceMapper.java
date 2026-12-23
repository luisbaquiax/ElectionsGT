package com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.persistence.mappers;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.enums.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.domain.models.Revision;
import com.luisbaquiax.electionsgt.modules.adminelectoral.inscripcion.infrastructure.persistence.entities.RevisionJpaEntity;

public final class RevisionPersistenceMapper {

    private RevisionPersistenceMapper() {
    }

    public static RevisionJpaEntity aEntidad(
            TipoTramite tramite,
            long solicitudId,
            Revision revision) {

        return new RevisionJpaEntity(
                null,
                tramite == TipoTramite.PARTIDO ? solicitudId : null,
                tramite == TipoTramite.CANDIDATURA ? solicitudId : null,
                revision.anterior(),
                revision.nuevo(),
                revision.motivo(),
                revision.usuarioId(),
                revision.fecha());
    }

    public static Revision aDominio(RevisionJpaEntity entidad) {
        return new Revision(
                entidad.getPreviousStatus(),
                entidad.getNewStatus(),
                entidad.getReason(),
                entidad.getActorUserId(),
                entidad.getActedAt());
    }
}
