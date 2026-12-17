package com.luisbaquiax.electionsgt.modules.users.infrastructure.persistence;

import com.luisbaquiax.electionsgt.modules.shared.Cui;
import com.luisbaquiax.electionsgt.modules.users.domain.models.Usuario;

final class UsuarioPersistenceMapper {

    private UsuarioPersistenceMapper() {
    }

    static UsuarioJpaEntity aEntidad(Usuario usuario) {
        return new UsuarioJpaEntity(
                usuario.id(),
                usuario.username(),
                usuario.cui() == null ? null : usuario.cui().valor(),
                usuario.correo(),
                usuario.passwordHash(),
                usuario.rol(),
                usuario.activo(),
                usuario.creadoEn());
    }

    static Usuario aDominio(UsuarioJpaEntity entidad) {
        return new Usuario(
                entidad.getId(),
                entidad.getUsername(),
                entidad.getCui() == null ? null : new Cui(entidad.getCui()),
                entidad.getEmail(),
                entidad.getPasswordHash(),
                entidad.getRole(),
                entidad.isActive(),
                entidad.getCreatedAt());
    }
}
