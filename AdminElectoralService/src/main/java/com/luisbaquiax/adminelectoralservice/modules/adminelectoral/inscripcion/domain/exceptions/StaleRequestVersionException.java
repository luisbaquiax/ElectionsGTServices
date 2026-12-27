package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** La solicitud cambió desde que la consultó. Vuelva a consultarla. */
public class StaleRequestVersionException extends ConflictException {

    public static final String CODE = "modificacion-concurrente";

    public StaleRequestVersionException() {
        super(CODE, "La solicitud cambió desde que la consultó. Vuelva a consultarla.");
    }
}
