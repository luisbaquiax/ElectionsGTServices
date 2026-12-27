package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;

/** El ciudadano ya emitió su voto; todo reintento responde lo mismo. */
public class AlreadyVotedException extends ConflictException {

    public static final String CODE = "ya-voto";

    public AlreadyVotedException() {
        super(CODE, "Ya emitió su voto en la elección.");
    }
}
