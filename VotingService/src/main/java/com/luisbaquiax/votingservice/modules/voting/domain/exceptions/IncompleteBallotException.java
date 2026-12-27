package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ValidationException;

/** La papeleta no tiene exactamente una opción por cargo. */
public class IncompleteBallotException extends ValidationException {

    public static final String CODE = "papeleta-incompleta";

    public IncompleteBallotException() {
        super(CODE, "La papeleta debe incluir una sola opción para cada cargo.");
    }
}
