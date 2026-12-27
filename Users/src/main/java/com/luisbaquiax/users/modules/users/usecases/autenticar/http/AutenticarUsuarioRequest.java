package com.luisbaquiax.users.modules.users.usecases.autenticar.http;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

record AutenticarUsuarioRequest(
        @Schema(description = "CUI del ciudadano o usuario del personal electoral.")
        @NotBlank(message = "El usuario es obligatorio.")
        String username,

        @NotBlank(message = "La contraseña es obligatoria.")
        String contrasena) {

    @Override
    public String toString() {
        return "AutenticarUsuarioRequest[datos omitidos]";
    }
}
