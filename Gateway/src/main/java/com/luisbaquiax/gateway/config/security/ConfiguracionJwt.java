package com.luisbaquiax.gateway.config.security;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/** Validación HS256 de los tokens. El Gateway no emite tokens. */
@Configuration
@EnableConfigurationProperties(PropiedadesJwt.class)
class ConfiguracionJwt {

    private static final int BYTES_MINIMOS = 32;

    /** Valida firma, vigencia y emisor. */
    @Bean
    JwtDecoder decodificadorJwt(PropiedadesJwt propiedades) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder
                .withSecretKey(claveSecreta(propiedades))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decodificador.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(propiedades.emisor()));
        return decodificador;
    }

    private static SecretKey claveSecreta(PropiedadesJwt propiedades) {
        byte[] bytes = propiedades.secreto().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < BYTES_MINIMOS)
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
