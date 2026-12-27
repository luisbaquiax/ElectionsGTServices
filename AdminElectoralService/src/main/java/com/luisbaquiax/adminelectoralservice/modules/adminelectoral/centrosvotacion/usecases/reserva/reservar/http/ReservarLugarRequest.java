package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.http;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

record ReservarLugarRequest(
        @NotNull(message = "La elección es obligatoria.")
        Long eleccionId,

        @NotNull(message = "El municipio es obligatorio.")
        @Pattern(regexp = "[0-9]{4}", message = "El municipio lleva 4 dígitos.")
        String municipio) {
}
