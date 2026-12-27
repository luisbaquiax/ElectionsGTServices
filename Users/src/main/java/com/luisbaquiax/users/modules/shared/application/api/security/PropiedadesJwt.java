package com.luisbaquiax.users.modules.shared.application.api.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.util.List;

/**
 * Propiedades {@code app.seguridad.jwt.*}.
 *
 * @param secreto              texto UTF-8 de al menos 32 bytes, igual en todos los servicios
 * @param emisor               claim {@code iss} de los tokens de usuario
 * @param serviciosAutorizados servicios que pueden llamar a {@code /internal/**}; es el claim
 *                             {@code iss} de sus tokens
 * @param expiracion           vigencia de los tokens de usuario
 */
@Validated
@ConfigurationProperties(prefix = "app.seguridad.jwt")
public record PropiedadesJwt(
        @NotBlank String secreto,
        @NotBlank String emisor,
        @NotNull List<String> serviciosAutorizados,
        @NotNull Duration expiracion) {

    @Override
    public String toString() {
        return "PropiedadesJwt[emisor=" + emisor + "]";
    }
}
