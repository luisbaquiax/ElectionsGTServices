package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.UnauthenticatedException;

/** El token de un ciudadano no trae su CUI. */
public class InvalidTokenException extends UnauthenticatedException {

    public static final String CODE = "token-invalido";

    public InvalidTokenException() {
        super(CODE, "El token no identifica al ciudadano.");
    }
}
