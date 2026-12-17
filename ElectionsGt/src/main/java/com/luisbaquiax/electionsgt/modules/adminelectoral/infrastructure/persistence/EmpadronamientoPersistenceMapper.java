package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

final class EmpadronamientoPersistenceMapper {

    private EmpadronamientoPersistenceMapper() {
    }

    static EmpadronamientoJpaEntity aEntidad(Empadronamiento empadronamiento) {
        return new EmpadronamientoJpaEntity(
                empadronamiento.id(),
                empadronamiento.eleccionId(),
                empadronamiento.ciudadano().valor(),
                empadronamiento.mesaId(),
                empadronamiento.municipio(),
                empadronamiento.habilitado(),
                empadronamiento.verificadoEn(),
                empadronamiento.registradoEn());
    }

    static Empadronamiento aDominio(EmpadronamientoJpaEntity entidad) {
        return new Empadronamiento(
                entidad.getId(),
                entidad.getElectionId(),
                new Cui(entidad.getCitizenCui()),
                entidad.getTableId(),
                entidad.getMunicipalityCode(),
                entidad.isEnabled(),
                entidad.getVerifiedAt(),
                entidad.getRegisteredAt());
    }

    static EmpadronamientoDetalle aDominio(EmpadronamientoFila fila) {
        return new EmpadronamientoDetalle(
                aDominio(fila.empadronamiento()),
                CentroPersistenceMapper.aDominio(fila.centro()),
                fila.mesa());
    }
}
