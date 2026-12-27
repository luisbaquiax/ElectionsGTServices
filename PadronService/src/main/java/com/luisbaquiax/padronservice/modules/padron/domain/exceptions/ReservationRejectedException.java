package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;

/** AdminElectoralService rechazó la reserva por un motivo ajeno al ciudadano. No la hizo. */
public class ReservationRejectedException extends ExternalServiceException {

    public static final String CODE = "reserva-rechazada";

    public ReservationRejectedException(Throwable causa) {
        super(CODE, "No se pudo asignar la mesa. Intente de nuevo más tarde.", null, causa);
    }
}
