package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;

/** La jornada de votación ya terminó. */
public class VotingClosedException extends ConflictException {

    public static final String CODE = "jornada-finalizada";

    public VotingClosedException() {
        super(CODE, "La jornada de votación terminó.");
    }
}
