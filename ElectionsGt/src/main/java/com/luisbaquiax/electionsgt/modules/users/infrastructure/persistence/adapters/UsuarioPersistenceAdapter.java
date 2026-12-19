package com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.adapters;

import com.luisbaquiax.electionsgt.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.application.port.out.IUsuarioRepository;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;
import com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.entities.UsuarioJpaEntity;
import com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.mappers.UsuarioPersistenceMapper;
import com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence.repositories.UsuarioJpaRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
@RequiredArgsConstructor
class UsuarioPersistenceAdapter implements IUsuarioRepository {

    private static final Set<String> RESTRICCIONES_DE_UNICIDAD =
            Set.of("uq_app_user_username", "uq_app_user_cui");

    private final UsuarioJpaRepository repositorio;

    @Override
    public boolean existePorUsername(String username) {
        return repositorio.existsByUsername(username);
    }

    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return repositorio.findByUsername(username).map(UsuarioPersistenceMapper::aDominio);
    }

    @Override
    public Optional<Usuario> buscarPorCui(Cui cui) {
        return repositorio.findByCui(cui.valor()).map(UsuarioPersistenceMapper::aDominio);
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        try {
            UsuarioJpaEntity guardado =
                    repositorio.saveAndFlush(UsuarioPersistenceMapper.aEntidad(usuario));
            return UsuarioPersistenceMapper.aDominio(guardado);
        } catch (DataIntegrityViolationException ex) {
            if (esCuentaDuplicada(ex))
                throw new ConflictException(
                        "cuenta-ya-registrada",
                        "Ya existe una cuenta con esos datos.");
            throw ex;
        }
    }

    private static boolean esCuentaDuplicada(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException restriccion
                && restriccion.getConstraintName() != null
                && RESTRICCIONES_DE_UNICIDAD.contains(restriccion.getConstraintName());
    }
}
