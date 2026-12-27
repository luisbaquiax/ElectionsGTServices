package com.luisbaquiax.users.modules.users.usecases.registrar.application;

import com.luisbaquiax.users.modules.users.domain.models.Rol;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;

import java.time.Instant;

public record RegistrarCiudadanoResult(
        Long id,
        String username,
        String correo,
        Rol rol,
        Instant creadoEn) {

    static RegistrarCiudadanoResult desde(Usuario usuario) {
        return new RegistrarCiudadanoResult(
                usuario.id(),
                usuario.username(),
                usuario.correo(),
                usuario.rol(),
                usuario.creadoEn());
    }
}
