package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;

/** Aún no hay escrutinio: la elección no se ha cerrado. */
public class ScrutinyNotAvailableException extends ConflictException {

    public static final String CODE = "escrutinio-no-disponible";

    public ScrutinyNotAvailableException() {
        super(CODE, "El escrutinio está disponible después de cerrar la elección.");
    }
}
