package com.luisbaquiax.adminelectoralservice.modules.renap.infrastructure.config;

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
 * @param vigenciaCatalogos tiempo que se conservan departamentos y municipios en memoria
 */
@Validated
@ConfigurationProperties(prefix = "app.renap")
public record PropiedadesRenap(
        @NotBlank String url,
        @NotBlank String clientId,
        @NotBlank String clientSecret,
        @NotNull @DurationMin(millis = 1) Duration tiempoConexion,
        @NotNull @DurationMin(millis = 1) Duration tiempoTotal,
        @NotNull @DurationMin(millis = 1) Duration vigenciaCatalogos) {

    @Override
    public String toString() {
        return "PropiedadesRenap[url=" + url + ", tiempoTotal=" + tiempoTotal + "]";
    }
}
