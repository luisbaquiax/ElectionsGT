package com.luisbaquiax.electionsgt.modules.users.application.port.out;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;

import java.util.Optional;

public interface IUsuarioRepository {

    boolean existePorUsername(String username);

    Optional<Usuario> buscarPorUsername(String username);

    Optional<Usuario> buscarPorCui(Cui cui);

    /** Lanza {@code ConflictException} si el username o el CUI ya tienen cuenta. */
    Usuario guardar(Usuario usuario);
}
