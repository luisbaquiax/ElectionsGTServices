package com.luisbaquiax.users.modules.users.infrastructure.persistence.mappers;

import com.luisbaquiax.users.modules.shared.Cui;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import com.luisbaquiax.users.modules.users.infrastructure.persistence.entities.UsuarioJpaEntity;

public final class UsuarioPersistenceMapper {

    private UsuarioPersistenceMapper() {
    }

    public static UsuarioJpaEntity aEntidad(Usuario usuario) {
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

    public static Usuario aDominio(UsuarioJpaEntity entidad) {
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
