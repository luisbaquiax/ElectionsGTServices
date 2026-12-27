package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.http;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record CrearCentroRequest(
        @NotNull(message = "El código es obligatorio.")
        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
        String nombre,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 250, message = "La dirección no puede superar 250 caracteres.")
        String direccion,

        @NotNull(message = "El departamento es obligatorio.")
        @Pattern(regexp = "[0-9]{2}", message = "El departamento debe tener 2 dígitos.")
        String departamento,

        @NotNull(message = "El municipio es obligatorio.")
        @Pattern(regexp = "[0-9]{4}", message = "El municipio debe tener 4 dígitos.")
        String municipio) {
}
