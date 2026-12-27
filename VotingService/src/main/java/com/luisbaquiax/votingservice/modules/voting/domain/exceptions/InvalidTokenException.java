package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.UnauthenticatedException;

/** El token no trae el CUI del ciudadano. */
public class InvalidTokenException extends UnauthenticatedException {

    public static final String CODE = "token-invalido";

    public InvalidTokenException() {
        super(CODE, "El token no identifica al ciudadano.");
    }
}
