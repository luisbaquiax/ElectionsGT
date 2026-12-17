package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.TipoTramite;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Revision;

final class RevisionPersistenceMapper {

    private RevisionPersistenceMapper() {
    }

    static RevisionJpaEntity aEntidad(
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

    static Revision aDominio(RevisionJpaEntity entidad) {
        return new Revision(
                entidad.getPreviousStatus(),
                entidad.getNewStatus(),
                entidad.getReason(),
                entidad.getActorUserId(),
                entidad.getActedAt());
    }
}
