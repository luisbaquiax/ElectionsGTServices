package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.http;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

record InscribirCandidaturaRequest(
        @NotNull(message = "El CUI es obligatorio.")
        @Pattern(regexp = "[0-9]{13}", message = "El CUI debe tener 13 dígitos.")
        String cui,

        @NotNull(message = "El cargo es obligatorio.")
        @Pattern(regexp = "PRESIDENCIA|ALCALDIA", message = "Use PRESIDENCIA o ALCALDIA.")
        String cargo,

        @Pattern(regexp = "([0-9]{4})?", message = "El municipio debe tener 4 dígitos.")
        String municipio,

        @NotNull(message = "La fotografía es obligatoria.")
        MultipartFile fotografia,

        @NotNull(message = "El documento legal es obligatorio.")
        MultipartFile documento) {

    /** Omite el CUI para que no llegue a los logs. */
    @Override
    public String toString() {
        return "InscribirCandidaturaRequest[cargo=" + cargo + ", municipio=" + municipio + "]";
    }
}
