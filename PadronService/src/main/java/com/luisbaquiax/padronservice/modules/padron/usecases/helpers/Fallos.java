package com.luisbaquiax.padronservice.modules.padron.usecases.helpers;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ElectionsException;

/** Convierte un error en el motivo que guarda la SAGA. */
public final class Fallos {

    private Fallos() {
    }

    /** El mensaje de un error inesperado puede llevar datos personales: no se guarda. */
    public static Fallo desde(RuntimeException ex) {
        return ex instanceof ElectionsException conocida
                ? new Fallo(conocida.getCode(), conocida.getMessage())
                : new Fallo("error-interno", "Ocurrió un error interno.");
    }
}
