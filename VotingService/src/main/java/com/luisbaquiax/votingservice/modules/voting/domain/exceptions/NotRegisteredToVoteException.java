package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ForbiddenException;

/** El ciudadano no está empadronado en la elección. */
public class NotRegisteredToVoteException extends ForbiddenException {

    public static final String CODE = "no-empadronado";

    public NotRegisteredToVoteException() {
        super(CODE, "No está empadronado en la elección.");
    }
}
