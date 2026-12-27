package com.luisbaquiax.users.modules.users.usecases.autenticar.http;

import com.luisbaquiax.users.modules.users.usecases.autenticar.application.AutenticarUsuarioCommand;
import com.luisbaquiax.users.modules.users.usecases.autenticar.application.AutenticarUsuarioResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class AutenticarUsuarioHttpMapper {

    private AutenticarUsuarioHttpMapper() {
    }

    static AutenticarUsuarioCommand aCommand(AutenticarUsuarioRequest request) {
        return new AutenticarUsuarioCommand(request.username(), request.contrasena());
    }

    static AutenticarUsuarioResponse aResponse(AutenticarUsuarioResult result) {
        return new AutenticarUsuarioResponse(
                result.token(),
                "Bearer",
                result.expiraEn(),
                result.rol().name());
    }
}
