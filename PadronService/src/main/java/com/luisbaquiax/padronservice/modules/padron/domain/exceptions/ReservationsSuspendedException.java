package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;

/** El circuito está abierto: la reserva no llegó a enviarse. */
public class ReservationsSuspendedException extends ExternalServiceException {

    public static final String CODE = "reservas-suspendidas";

    public ReservationsSuspendedException(Throwable causa) {
        super(
                CODE,
                "La asignación de mesas no está disponible. Intente de nuevo más tarde.",
                null,
                causa);
    }
}
