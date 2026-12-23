package com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.mappers;

import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.application.readmodel.CentroConOcupacion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.entities.CentroJpaEntity;
import com.luisbaquiax.electionsgt.modules.adminelectoral.centrosvotacion.infrastructure.persistence.repositories.CentroOcupacionFila;

public final class CentroPersistenceMapper {

    private CentroPersistenceMapper() {
    }

    public static CentroJpaEntity aEntidad(Centro centro) {
        return new CentroJpaEntity(
                centro.id(),
                centro.eleccionId(),
                centro.codigo(),
                centro.nombre(),
                centro.direccion(),
                centro.departamento(),
                centro.municipio(),
                centro.creadoEn());
    }

    public static Centro aDominio(CentroJpaEntity entidad) {
        return new Centro(
                entidad.getId(),
                entidad.getElectionId(),
                entidad.getCode(),
                entidad.getName(),
                entidad.getAddress(),
                entidad.getDepartmentCode(),
                entidad.getMunicipalityCode(),
                entidad.getCreatedAt());
    }

    public static CentroConOcupacion aDominio(CentroOcupacionFila fila) {
        return new CentroConOcupacion(
                aDominio(fila.centro()),
                fila.mesas(),
                fila.capacidad(),
                fila.ocupados());
    }
}
