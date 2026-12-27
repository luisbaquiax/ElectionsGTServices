package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.http;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record ModificarMesaRequest(
        @NotNull(message = "La capacidad es obligatoria.")
        @Positive(message = "La capacidad debe ser mayor que cero.")
        Integer capacidad) {
}
