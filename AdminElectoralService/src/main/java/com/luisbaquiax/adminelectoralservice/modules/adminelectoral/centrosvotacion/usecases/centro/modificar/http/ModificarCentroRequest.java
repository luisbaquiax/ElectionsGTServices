package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.http;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record ModificarCentroRequest(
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
