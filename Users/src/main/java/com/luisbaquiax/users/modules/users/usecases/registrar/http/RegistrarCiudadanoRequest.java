package com.luisbaquiax.users.modules.users.usecases.registrar.http;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegistrarCiudadanoRequest(
        @Schema(example = "2456789010901")
        @NotNull(message = "El CUI es obligatorio.")
        @Pattern(regexp = "\\d{13}", message = "El CUI debe tener exactamente 13 dígitos.")
        String cui,

        @Schema(example = "ciudadano@example.com")
        @NotBlank(message = "El correo es obligatorio.")
        @Email(message = "El correo no tiene un formato válido.")
        @Size(max = 254, message = "El correo no puede superar 254 caracteres.")
        String correo,

        @Schema(description = "De 8 caracteres a 72 bytes.", example = "clave-de-prueba")
        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.")
        String contrasena) {

    @Override
    public String toString() {
        return "RegistrarCiudadanoRequest[datos omitidos]";
    }
}
