package com.luisbaquiax.gateway.config.security;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades {@code app.seguridad.jwt.*}.
 *
 * @param secreto texto UTF-8 de al menos 32 bytes, el mismo con que firma UsersService
 * @param emisor  claim {@code iss} que se exige al validar
 */
@Validated
@ConfigurationProperties(prefix = "app.seguridad.jwt")
public record PropiedadesJwt(@NotBlank String secreto, @NotBlank String emisor) {

    @Override
    public String toString() {
        return "PropiedadesJwt[emisor=" + emisor + "]";
    }
}
