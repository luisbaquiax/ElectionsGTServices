package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** El lugar de esta solicitud ya se liberó. */
public class ReservationReleasedException extends ConflictException {

    public static final String CODE = "reserva-liberada";

    public ReservationReleasedException() {
        super(CODE, "El lugar de esta solicitud ya se liberó.");
    }
}
