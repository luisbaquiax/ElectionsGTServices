package com.luisbaquiax.users.modules.users.usecases.autenticar.application;

public record AutenticarUsuarioCommand(String username, String contrasena) {

    @Override
    public String toString() {
        return "AutenticarUsuarioCommand[datos omitidos]";
    }
}
