package com.luisbaquiax.notificationservice.modules.shared.internal.config.security;

import com.luisbaquiax.notificationservice.modules.shared.application.api.security.PropiedadesJwt;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/** Validación HS256. Los tokens de usuario los emite Users; este servicio solo firma los suyos. */
@Configuration
@EnableConfigurationProperties(PropiedadesJwt.class)
class ConfiguracionJwt {

    private static final int BYTES_MINIMOS = 32;

    @Bean
    JwtEncoder codificadorJwt(PropiedadesJwt propiedades) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(claveSecreta(propiedades)));
    }

    /** Valida firma, vigencia, emisor y que el rol corresponda a ese emisor. */
    @Bean
    JwtDecoder decodificadorJwt(PropiedadesJwt propiedades) {
        NimbusJwtDecoder decodificador = NimbusJwtDecoder
                .withSecretKey(claveSecreta(propiedades))
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decodificador.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(),
                new ValidadorEmisor(propiedades)));
        return decodificador;
    }

    /** Convierte el claim {@code roles} en autoridades con prefijo {@code ROLE_}. */
    @Bean
    JwtAuthenticationConverter convertidorDeRoles() {
        JwtGrantedAuthoritiesConverter autoridades = new JwtGrantedAuthoritiesConverter();
        autoridades.setAuthoritiesClaimName("roles");
        autoridades.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(autoridades);
        return convertidor;
    }

    private static SecretKey claveSecreta(PropiedadesJwt propiedades) {
        byte[] bytes = propiedades.secreto().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < BYTES_MINIMOS)
            throw new IllegalStateException("JWT_SECRET debe tener al menos 32 bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
}
