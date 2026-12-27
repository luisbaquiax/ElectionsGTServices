package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.persistence;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;

public final class Restricciones {

    private Restricciones() {
    }

    /** Nombre de la restricción incumplida, o una cadena vacía si no se conoce. */
    public static String incumplida(DataIntegrityViolationException ex) {
        return ex.getCause() instanceof ConstraintViolationException restriccion
                && restriccion.getConstraintName() != null
                ? restriccion.getConstraintName()
                : "";
    }
}
