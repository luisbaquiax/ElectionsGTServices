package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;

/** La participación se consulta desde la apertura. */
public class TurnoutNotAvailableException extends ConflictException {

    public static final String CODE = "participacion-no-disponible";

    public TurnoutNotAvailableException() {
        super(CODE, "La participación se consulta desde la apertura de la elección.");
    }
}
