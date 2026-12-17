package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Centro;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.CentroConOcupacion;

final class CentroPersistenceMapper {

    private CentroPersistenceMapper() {
    }

    static CentroJpaEntity aEntidad(Centro centro) {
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

    static Centro aDominio(CentroJpaEntity entidad) {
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

    static CentroConOcupacion aDominio(CentroOcupacionFila fila) {
        return new CentroConOcupacion(
                aDominio(fila.centro()),
                fila.mesas(),
                fila.capacidad(),
                fila.ocupados());
    }
}
