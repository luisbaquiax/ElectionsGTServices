package com.luisbaquiax.adminelectoralservice.modules.shared;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.errors.ValidationException;

import java.util.Objects;

/**
 * Código Único de Identificación de 13 dígitos.
 */
public record Cui(String valor) {

    public Cui {
        Objects.requireNonNull(valor, "El CUI es obligatorio");
        if (!valor.matches("\\d{13}"))
            throw new ValidationException(
                    "cui-invalido", "El CUI debe tener exactamente 13 dígitos.");
    }

    public String enmascarado() {
        return "*********" + valor.substring(9);
    }

    @Override
    public String toString() {
        return enmascarado();
    }
}
