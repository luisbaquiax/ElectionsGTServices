package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.NotFoundException;

/** La elección no existe o todavía no se ha programado. */
public class ElectionNotFoundException extends NotFoundException {

    public static final String CODE = "eleccion-no-encontrada";

    public ElectionNotFoundException() {
        super(CODE, "La elección no existe o aún no admite empadronamientos.");
    }
}
