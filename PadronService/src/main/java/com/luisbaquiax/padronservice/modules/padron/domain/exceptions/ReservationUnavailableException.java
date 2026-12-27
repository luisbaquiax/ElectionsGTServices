package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;

/** La reserva falló sin una respuesta definitiva: no se sabe si el lugar quedó ocupado. */
public class ReservationUnavailableException extends ExternalServiceException {

    public static final String CODE = "reserva-no-disponible";

    public ReservationUnavailableException(Throwable causa) {
        super(CODE, "No se pudo asignar la mesa. Intente de nuevo más tarde.", null, causa);
    }
}
