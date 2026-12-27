package com.luisbaquiax.users.modules.users.domain.models;

import com.luisbaquiax.users.modules.shared.Cui;

import java.time.Instant;

/** Cuenta de acceso. El id es nulo hasta guardarla y el CUI solo existe en ciudadanos. */
public record Usuario(
        Long id,
        String username,
        Cui cui,
        String correo,
        String passwordHash,
        Rol rol,
        boolean activo,
        Instant creadoEn) {

    public static Usuario registrarCiudadano(
            Cui cui,
            String correo,
            String passwordHash,
            Instant creadoEn) {

        return new Usuario(
                null,
                cui.valor(),
                cui,
                correo,
                passwordHash,
                Rol.CIUDADANO,
                true,
                creadoEn);
    }

    public static Usuario crearPersonal(
            String username,
            String correo,
            String passwordHash,
            Rol rol,
            Instant creadoEn) {

        if (rol == Rol.CIUDADANO)
            throw new IllegalArgumentException("El personal no puede tener rol CIUDADANO");
        return new Usuario(null, username, null, correo, passwordHash, rol, true, creadoEn);
    }

    @Override
    public String toString() {
        return "Usuario[id=" + id + ", rol=" + rol + ", activo=" + activo + "]";
    }
}
