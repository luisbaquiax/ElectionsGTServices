package com.luisbaquiax.users.modules.users.domain.exceptions;

import com.luisbaquiax.users.modules.shared.application.api.errors.UnauthenticatedException;

/** Usuario inexistente, contraseña incorrecta o cuenta inactiva: no se distingue cuál. */
public class InvalidCredentialsException extends UnauthenticatedException {

    public static final String CODE = "credenciales-invalidas";

    public InvalidCredentialsException() {
        super(CODE, "El usuario o la contraseña no son correctos.");
    }
}
