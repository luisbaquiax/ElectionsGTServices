package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** AdminElectoralService informó que la elección ya no está programada. */
public class ElectionStateNotAllowedException extends ConflictException {

    public static final String CODE = "eleccion-estado-no-permitido";

    public ElectionStateNotAllowedException() {
        super(CODE, "La elección no está en un estado que admita empadronamientos.");
    }
}
