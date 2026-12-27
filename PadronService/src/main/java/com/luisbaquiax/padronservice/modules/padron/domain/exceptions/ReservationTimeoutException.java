package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceTimeoutException;

/** La reserva no respondió a tiempo: no se sabe si el lugar quedó ocupado. */
public class ReservationTimeoutException extends ExternalServiceTimeoutException {

    public static final String CODE = "reserva-tiempo-agotado";

    public ReservationTimeoutException(Throwable causa) {
        super(CODE, "La asignación de la mesa no respondió a tiempo. Intente más tarde.", causa);
    }
}
