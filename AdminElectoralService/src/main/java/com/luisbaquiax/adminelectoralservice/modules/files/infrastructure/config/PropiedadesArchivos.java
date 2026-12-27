package com.luisbaquiax.adminelectoralservice.modules.files.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.archivos.*}.
 *
 * @param tiempoConexion límite para abrir la conexión
 * @param tiempoTotal    límite de cada llamada al almacenamiento, incluido el contenido
 */
@Validated
@ConfigurationProperties(prefix = "app.archivos")
public record PropiedadesArchivos(
        @NotBlank String url,
        @NotBlank String usuario,
        @NotBlank String contrasena,
        @NotBlank String bucket,
        @NotNull @DurationMin(millis = 1) Duration tiempoConexion,
        @NotNull @DurationMin(millis = 1) Duration tiempoTotal) {

    @Override
    public String toString() {
        return "PropiedadesArchivos[url=" + url + ", bucket=" + bucket + "]";
    }
}
