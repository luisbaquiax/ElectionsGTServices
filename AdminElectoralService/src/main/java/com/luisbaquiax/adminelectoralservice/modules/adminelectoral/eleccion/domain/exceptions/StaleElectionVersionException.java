package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** La elección cambió desde que la consultó. Vuelva a consultarla. */
public class StaleElectionVersionException extends ConflictException {

    public static final String CODE = "modificacion-concurrente";

    public StaleElectionVersionException() {
        super(CODE, "La elección cambió desde que la consultó. Vuelva a consultarla.");
    }
}
