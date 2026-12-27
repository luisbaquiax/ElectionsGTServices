package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.BusinessRuleException;

/** Una selección no corresponde a la papeleta del ciudadano. */
public class CandidacyNotOnBallotException extends BusinessRuleException {

    public static final String CODE = "candidatura-fuera-de-papeleta";

    public CandidacyNotOnBallotException() {
        super(CODE, "Una de las opciones elegidas no está en su papeleta.");
    }
}
