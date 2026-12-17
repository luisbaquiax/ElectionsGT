package com.luisbaquiax.electionsgt.modules.adminelectoral.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.adminelectoral.application.api.EstadoEleccion;
import com.luisbaquiax.electionsgt.modules.adminelectoral.application.port.out.IEleccionRepository;
import com.luisbaquiax.electionsgt.modules.adminelectoral.domain.models.Eleccion;
import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.electionsgt.modules.shared.application.api.pagination.SolicitudPagina;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
class EleccionPersistenceAdapter implements IEleccionRepository {

    private static final Sort RECIENTES_PRIMERO = Sort.by("id").descending();

    private final EleccionJpaRepository repositorio;

    @Override
    public Optional<Eleccion> buscar(String codigo) {
        return repositorio.findByCode(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> buscarPorId(long id) {
        return repositorio.findById(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquear(String codigo) {
        return repositorio.bloquear(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearPorId(long id) {
        return repositorio.bloquearPorId(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearCompartida(String codigo) {
        return repositorio.bloquearCompartida(codigo).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Eleccion> bloquearCompartidaPorId(long id) {
        return repositorio.bloquearCompartidaPorId(id).map(EleccionPersistenceMapper::aDominio);
    }

    @Override
    public boolean existeSinPublicar() {
        return repositorio.existsByStatusNot(EstadoEleccion.PUBLICADA);
    }

    @Override
    public Pagina<Eleccion> listar(SolicitudPagina solicitud) {
        return Paginacion.convertir(repositorio
                .findAll(Paginacion.pedir(solicitud, RECIENTES_PRIMERO))
                .map(EleccionPersistenceMapper::aDominio));
    }

    @Override
    public Eleccion guardar(Eleccion eleccion) {
        try {
            return EleccionPersistenceMapper.aDominio(
                    repositorio.saveAndFlush(EleccionPersistenceMapper.aEntidad(eleccion)));
        } catch (DataIntegrityViolationException ex) {
            throw switch (Restricciones.incumplida(ex)) {
                case "uq_election_code" -> new ConflictException(
                        "eleccion-codigo-repetido",
                        "Ya existe una elección con ese código.");
                case "ux_election_single_open" -> new ConflictException(
                        "eleccion-en-curso",
                        "Ya existe una elección que no se ha publicado.");
                default -> ex;
            };
        }
    }
}
