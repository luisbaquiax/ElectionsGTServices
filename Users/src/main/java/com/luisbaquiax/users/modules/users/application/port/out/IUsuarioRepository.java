package com.luisbaquiax.users.modules.users.application.port.out;

import com.luisbaquiax.users.modules.users.domain.models.Usuario;

import java.util.Optional;

public interface IUsuarioRepository {

    boolean existePorUsername(String username);

    Optional<Usuario> buscarPorUsername(String username);

    Optional<Usuario> buscarPorCui(String cui);

    /** Lanza {@code ConflictException} si el username o el CUI ya tienen cuenta. */
    Usuario guardar(Usuario usuario);
}
