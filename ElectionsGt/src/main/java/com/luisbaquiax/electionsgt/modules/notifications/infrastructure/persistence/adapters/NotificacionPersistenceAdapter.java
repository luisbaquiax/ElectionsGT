package com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.adapters;

import com.luisbaquiax.electionsgt.modules.notifications.application.port.out.INotificacionRepository;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.EstadoEnvio;
import com.luisbaquiax.electionsgt.modules.notifications.domain.models.Notificacion;
import com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.entities.NotificacionJpaEntity;
import com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.mappers.NotificacionPersistenceMapper;
import com.luisbaquiax.electionsgt.modules.notifications.infrastructure.persistence.repositories.NotificacionJpaRepository;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class NotificacionPersistenceAdapter implements INotificacionRepository {

    private static final Sort RECIENTES_PRIMERO = Sort.by("id").descending();

    private final NotificacionJpaRepository repositorio;

    @Override
    public Optional<Notificacion> buscar(long id) {
        return repositorio.findById(id).map(NotificacionPersistenceMapper::aDominio);
    }

    @Override
    public Pagina<Notificacion> listar(EstadoEnvio estado, SolicitudPagina solicitud) {
        PageRequest pedido = PageRequest.of(
                solicitud.pagina(),
                solicitud.tamano(),
                RECIENTES_PRIMERO);
        Page<NotificacionJpaEntity> pagina = estado == null
                ? repositorio.findAll(pedido)
                : repositorio.findBySendStatus(estado, pedido);
        return new Pagina<>(
                pagina.map(NotificacionPersistenceMapper::aDominio).getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements());
    }

    @Override
    public Notificacion guardar(Notificacion notificacion) {
        return NotificacionPersistenceMapper.aDominio(
                repositorio.saveAndFlush(NotificacionPersistenceMapper.aEntidad(notificacion)));
    }

    @Override
    public boolean volverAPendiente(long id) {
        return repositorio.volverAPendiente(id) == 1;
    }

    @Override
    public int marcarPendientesComoFallidas(String error) {
        return repositorio.marcarPendientesComoFallidas(error);
    }
}
