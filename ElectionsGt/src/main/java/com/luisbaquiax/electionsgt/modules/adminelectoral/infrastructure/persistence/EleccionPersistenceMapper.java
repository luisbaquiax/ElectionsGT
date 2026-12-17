package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Calendario;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;

final class EleccionPersistenceMapper {

    private EleccionPersistenceMapper() {
    }

    static EleccionJpaEntity aEntidad(Eleccion eleccion) {
        Calendario calendario = eleccion.calendario();
        return new EleccionJpaEntity(
                eleccion.id(),
                eleccion.codigo(),
                eleccion.nombre(),
                calendario.limitePartidos(),
                calendario.limiteCandidaturas(),
                calendario.limiteEmpadronamiento(),
                calendario.inicioJornada(),
                calendario.cierreJornada(),
                eleccion.estado(),
                eleccion.version(),
                eleccion.creadaEn(),
                eleccion.actualizadaEn());
    }

    static Eleccion aDominio(EleccionJpaEntity entidad) {
        return new Eleccion(
                entidad.getId(),
                entidad.getCode(),
                entidad.getName(),
                new Calendario(
                        entidad.getPartyRegistrationDeadline(),
                        entidad.getCandidacyRegistrationDeadline(),
                        entidad.getVoterRegistrationDeadline(),
                        entidad.getVotingStart(),
                        entidad.getVotingEnd()),
                entidad.getStatus(),
                entidad.getVersion(),
                entidad.getCreatedAt(),
                entidad.getUpdatedAt());
    }
}
