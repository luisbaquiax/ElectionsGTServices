package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** Las mesas de su municipio de residencia están llenas. */
public class NoCapacityException extends ConflictException {

    public static final String CODE = "sin-cupo";

    public NoCapacityException() {
        super(CODE, "Las mesas de su municipio de residencia están llenas.");
    }
}
