package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.repositories;

import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificacionJpaRepository extends JpaRepository<NotificacionJpaEntity, Long> {

    Page<NotificacionJpaEntity> findBySendStatus(EstadoEnvio sendStatus, Pageable pagina);

    @Modifying
    @Query("""
            update NotificacionJpaEntity n set n.sendStatus = EstadoEnvio.PENDIENTE
            where n.id = :id and n.sendStatus = EstadoEnvio.FALLIDA
            """)
    int volverAPendiente(@Param("id") long id);

    @Modifying
    @Query("""
            update NotificacionJpaEntity n
            set n.sendStatus = EstadoEnvio.FALLIDA, n.lastError = :error
            where n.sendStatus = EstadoEnvio.PENDIENTE
            """)
    int marcarPendientesComoFallidas(@Param("error") String error);
}
