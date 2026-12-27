package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EstadoSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoSaga;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ConflictException;

/** La SAGA ya no está en el paso que exige la operación; por ejemplo, porque se compensó. */
public class SagaTransitionNotAllowedException extends ConflictException {

    public static final String CODE = "saga-transicion-no-permitida";

    public SagaTransitionNotAllowedException(EstadoSaga estado, PasoSaga paso) {
        super(CODE, "La solicitud está " + estado + " en el paso " + paso
                + " y no admite la operación.");
    }
}
