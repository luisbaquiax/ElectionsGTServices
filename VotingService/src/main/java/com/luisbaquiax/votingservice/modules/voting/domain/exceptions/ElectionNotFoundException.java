package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.NotFoundException;

/** La elección pedida no existe. */
public class ElectionNotFoundException extends NotFoundException {

    public static final String CODE = "eleccion-no-encontrada";

    public ElectionNotFoundException() {
        super(CODE, "La elección no existe.");
    }
}
