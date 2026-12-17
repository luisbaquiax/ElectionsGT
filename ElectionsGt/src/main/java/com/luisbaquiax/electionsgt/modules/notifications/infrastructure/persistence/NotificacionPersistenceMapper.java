package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Mensaje;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;

final class NotificacionPersistenceMapper {

    private NotificacionPersistenceMapper() {
    }

    static NotificacionJpaEntity aEntidad(Notificacion notificacion) {
        return new NotificacionJpaEntity(
                notificacion.id(),
                notificacion.destinatario(),
                notificacion.tramite(),
                notificacion.referenciaId(),
                notificacion.estadoTramite(),
                notificacion.motivo(),
                notificacion.mensaje().asunto(),
                notificacion.mensaje().cuerpo(),
                notificacion.estado(),
                notificacion.intentos(),
                notificacion.ultimoError(),
                notificacion.creadaEn(),
                notificacion.enviadaEn());
    }

    static Notificacion aDominio(NotificacionJpaEntity entidad) {
        return new Notificacion(
                entidad.getId(),
                entidad.getRecipientEmail(),
                entidad.getProcedureType(),
                entidad.getReferenceId(),
                entidad.getProcedureStatus(),
                entidad.getReason(),
                new Mensaje(entidad.getSubject(), entidad.getBody()),
                entidad.getSendStatus(),
                entidad.getAttempts(),
                entidad.getLastError(),
                entidad.getCreatedAt(),
                entidad.getSentAt());
    }
}
