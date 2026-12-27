package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application;

import com.luisbaquiax.users.modules.users.domain.models.Usuario;

public record ConsultarContactoResult(String correo) {

    static ConsultarContactoResult desde(Usuario usuario) {
        return new ConsultarContactoResult(usuario.correo());
    }

    @Override
    public String toString() {
        return "ConsultarContactoResult[datos omitidos]";
    }
}
