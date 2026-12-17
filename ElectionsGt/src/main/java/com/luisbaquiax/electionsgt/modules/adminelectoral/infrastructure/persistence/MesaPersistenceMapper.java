package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Mesa;

final class MesaPersistenceMapper {

    private MesaPersistenceMapper() {
    }

    static MesaJpaEntity aEntidad(Mesa mesa) {
        return new MesaJpaEntity(
                mesa.id(),
                mesa.centroId(),
                mesa.codigo(),
                mesa.capacidad(),
                mesa.ocupados());
    }

    static Mesa aDominio(MesaJpaEntity entidad) {
        return new Mesa(
                entidad.getId(),
                entidad.getCenterId(),
                entidad.getCode(),
                entidad.getCapacity(),
                entidad.getOccupied());
    }
}
