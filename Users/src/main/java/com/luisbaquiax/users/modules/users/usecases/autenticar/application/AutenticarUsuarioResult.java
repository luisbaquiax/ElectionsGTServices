package com.luisbaquiax.users.modules.users.usecases.autenticar.application;

import com.luisbaquiax.users.modules.users.domain.models.Rol;

import java.time.Instant;

public record AutenticarUsuarioResult(String token, Instant expiraEn, Rol rol) {

    @Override
    public String toString() {
        return "AutenticarUsuarioResult[expiraEn=" + expiraEn + ", rol=" + rol + "]";
    }
}
