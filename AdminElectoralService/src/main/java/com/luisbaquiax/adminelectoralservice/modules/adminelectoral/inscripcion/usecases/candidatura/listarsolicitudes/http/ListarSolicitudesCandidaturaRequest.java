package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.http;

import jakarta.validation.constraints.Pattern;

/** Un filtro vacío no filtra. */
record ListarSolicitudesCandidaturaRequest(
        @Pattern(
                regexp = "PENDIENTE|OBSERVADO|RECHAZADO|APROBADO",
                message = "Use PENDIENTE, OBSERVADO, RECHAZADO o APROBADO.")
        String estado,

        @Pattern(regexp = "PRESIDENCIA|ALCALDIA", message = "Use PRESIDENCIA o ALCALDIA.")
        String cargo,

        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {
}
