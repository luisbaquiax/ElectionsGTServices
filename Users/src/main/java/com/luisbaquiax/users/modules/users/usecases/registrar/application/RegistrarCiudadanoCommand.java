package com.luisbaquiax.users.modules.users.usecases.registrar.application;

public record RegistrarCiudadanoCommand(String cui, String correo, String contrasena) {

    @Override
    public String toString() {
        return "RegistrarCiudadanoCommand[datos omitidos]";
    }
}
