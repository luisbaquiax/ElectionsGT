package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.mappers;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Contenido;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;

public final class NotificacionPersistenceMapper {

    private NotificacionPersistenceMapper() {
    }

    public static NotificacionJpaEntity aEntidad(Notificacion notificacion) {
        return new NotificacionJpaEntity(
                notificacion.id(),
                notificacion.destinatario(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                notificacion.contenido().asunto(),
                notificacion.contenido().datos(),
                notificacion.estado(),
                notificacion.intentos(),
                notificacion.ultimoError(),
                notificacion.creadaEn(),
                notificacion.enviadaEn());
    }

    public static Notificacion aDominio(NotificacionJpaEntity entidad) {
        return new Notificacion(
                entidad.getId(),
                entidad.getRecipientEmail(),
                entidad.getProcedureType(),
                entidad.getReferenceId(),
                entidad.getProcedureStatus(),
                entidad.getReason(),
                new Contenido(entidad.getSubject(), entidad.getData()),
                entidad.getSendStatus(),
                entidad.getAttempts(),
                entidad.getLastError(),
                entidad.getCreatedAt(),
                entidad.getSentAt());
    }
}
