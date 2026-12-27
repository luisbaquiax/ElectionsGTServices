package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** No quedan lugares en la mesa o en el municipio de residencia. */
public class NoCapacityException extends ConflictException {

    public static final String CODE = "sin-cupo";

    public NoCapacityException() {
        super(CODE, "Las mesas de su municipio de residencia están llenas.");
    }
}
