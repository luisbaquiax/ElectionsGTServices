package com.luisbaquiax.users.modules.users.usecases.registrar.http;

import com.luisbaquiax.users.modules.users.usecases.registrar.application.RegistrarCiudadanoCommand;
import com.luisbaquiax.users.modules.users.usecases.registrar.application.RegistrarCiudadanoResult;

/** Traduce entre el contrato HTTP y el del caso de uso. */
final class RegistrarCiudadanoHttpMapper {

    private RegistrarCiudadanoHttpMapper() {
    }

    static RegistrarCiudadanoCommand aCommand(RegistrarCiudadanoRequest request) {
        return new RegistrarCiudadanoCommand(
                request.cui(),
                request.correo(),
                request.contrasena());
    }

    static RegistrarCiudadanoResponse aResponse(RegistrarCiudadanoResult result) {
        return new RegistrarCiudadanoResponse(
                result.id(),
                result.username(),
                result.correo(),
                result.rol().name(),
                result.creadoEn());
    }
}
