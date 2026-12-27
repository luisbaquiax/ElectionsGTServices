package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.UnauthenticatedException;

/** El token de un ciudadano no trae su CUI. */
public class InvalidTokenException extends UnauthenticatedException {

    public static final String CODE = "token-invalido";

    public InvalidTokenException() {
        super(CODE, "El token no identifica al ciudadano.");
    }
}
