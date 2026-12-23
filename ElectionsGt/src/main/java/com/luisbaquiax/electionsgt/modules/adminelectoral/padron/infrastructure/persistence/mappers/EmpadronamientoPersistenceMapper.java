package com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.mappers;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers.CentroPersistenceMapper;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.domain.models.Empadronamiento;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.application.readmodel.EmpadronamientoDetalle;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.entities.EmpadronamientoJpaEntity;
import com.luisbaquiax.electionsgt.modules.adminelectoral.padron.infrastructure.persistence.repositories.EmpadronamientoFila;
import com.luisbaquiax.electionsgt.modules.shared.Cui;

public final class EmpadronamientoPersistenceMapper {

    private EmpadronamientoPersistenceMapper() {
    }

    public static EmpadronamientoJpaEntity aEntidad(Empadronamiento empadronamiento) {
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

    public static Empadronamiento aDominio(EmpadronamientoJpaEntity entidad) {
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

    public static EmpadronamientoDetalle aDominio(EmpadronamientoFila fila) {
        return new EmpadronamientoDetalle(
                aDominio(fila.empadronamiento()),
                CentroPersistenceMapper.aDominio(fila.centro()),
                fila.mesa());
    }
}
