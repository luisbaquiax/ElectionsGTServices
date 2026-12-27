package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoEleccion;

/** Solo se vota con la elección ABIERTA. */
public class ElectionStateNotAllowedException extends ConflictException {

    public static final String CODE = "eleccion-estado-no-permitido";

    public ElectionStateNotAllowedException(EstadoEleccion actual) {
        super(
                CODE,
                "La elección está en " + actual
                        + " y solo se vota en " + EstadoEleccion.ABIERTA + ".");
    }
}
