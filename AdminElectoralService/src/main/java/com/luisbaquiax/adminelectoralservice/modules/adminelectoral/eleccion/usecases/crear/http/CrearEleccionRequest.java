package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.http;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.OptBoolean;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

record CrearEleccionRequest(
        @NotNull(message = "El código es obligatorio.")
        @Pattern(
                regexp = "[A-Z0-9-]{1,30}",
                message = "Use de 1 a 30 mayúsculas, números o guiones.")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres.")
        String nombre,

        @NotNull(message = "El calendario es obligatorio.")
        @Valid
        Calendario calendario) {

    /** Fechas en hora de Guatemala, sin desfase. Con {@code Z} u otro desfase responde 400. */
    record Calendario(
            @NotNull(message = "El límite de partidos es obligatorio.")
            @JsonFormat(lenient = OptBoolean.FALSE)
            LocalDateTime limitePartidos,

            @NotNull(message = "El límite de candidaturas es obligatorio.")
            @JsonFormat(lenient = OptBoolean.FALSE)
            LocalDateTime limiteCandidaturas,

            @NotNull(message = "El límite de empadronamiento es obligatorio.")
            @JsonFormat(lenient = OptBoolean.FALSE)
            LocalDateTime limiteEmpadronamiento,

            @NotNull(message = "El inicio de la jornada es obligatorio.")
            @JsonFormat(lenient = OptBoolean.FALSE)
            LocalDateTime inicioJornada,

            @NotNull(message = "El cierre de la jornada es obligatorio.")
            @JsonFormat(lenient = OptBoolean.FALSE)
            LocalDateTime cierreJornada) {
    }
}
