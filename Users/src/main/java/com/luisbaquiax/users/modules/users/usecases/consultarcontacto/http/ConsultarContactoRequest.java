package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.http;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

record ConsultarContactoRequest(
        @NotBlank(message = "El CUI es obligatorio.")
        @Pattern(regexp = "[0-9]{13}", message = "El CUI debe tener 13 dígitos.")
        String cui) {

    @Override
    public String toString() {
        return "ConsultarContactoRequest[datos omitidos]";
    }
}
