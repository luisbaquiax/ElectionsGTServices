package com.luisbaquiax.padronservice.modules.renap.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.time.DurationMin;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.renap.*}.
 *
 * @param tiempoConexion    límite para abrir la conexión
 * @param tiempoTotal       límite de la consulta completa, incluida la obtención del token
 */
@Validated
@ConfigurationProperties(prefix = "app.renap")
public record PropiedadesRenap(
        @NotBlank String url,
        @NotBlank String clientId,
        @NotBlank String clientSecret,
        @NotNull @DurationMin(millis = 1) Duration tiempoConexion,
        @NotNull @DurationMin(millis = 1) Duration tiempoTotal) {

    @Override
    public String toString() {
        return "PropiedadesRenap[url=" + url + ", tiempoTotal=" + tiempoTotal + "]";
    }
}
