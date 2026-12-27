package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** Ya está empadronado en la elección. */
public class AlreadyRegisteredToVoteException extends ConflictException {

    public static final String CODE = "ya-empadronado";

    public AlreadyRegisteredToVoteException() {
        super(CODE, "Ya está empadronado en la elección.");
    }
}
