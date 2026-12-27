package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.http;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

record CrearMesaRequest(
        @NotNull(message = "El código es obligatorio.")
        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String codigo,

        @NotNull(message = "La capacidad es obligatoria.")
        @Positive(message = "La capacidad debe ser mayor que cero.")
        Integer capacidad) {
}
