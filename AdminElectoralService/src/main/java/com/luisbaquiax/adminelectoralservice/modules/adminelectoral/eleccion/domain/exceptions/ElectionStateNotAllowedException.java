package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.domain.exceptions;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoEleccion;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ConflictException;

/** La elección no está en el estado que exige la operación. */
public class ElectionStateNotAllowedException extends ConflictException {

    public static final String CODE = "eleccion-estado-no-permitido";

    public ElectionStateNotAllowedException(EstadoEleccion actual, EstadoEleccion requerido) {
        super(CODE, "La elección está en " + actual + " y la operación exige " + requerido + ".");
    }
}
