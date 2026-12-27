package com.luisbaquiax.adminelectoralservice;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

/** Firma tokens con el secreto ficticio de las pruebas y la hora real. */
public final class TokensPrueba {

    private static final String SECRETO = "secreto-ficticio-solo-para-las-pruebas-automatizadas";

    private TokensPrueba() {
    }

    /** Como los que emite Users. */
    public static String ciudadano(String cui) {
        return firmar(claims("electionsgt", "CIUDADANO").claim("cui", cui).build());
    }

    public static String administrador() {
        return firmar(claims("electionsgt", "ADMINISTRADOR_ELECTORAL").build());
    }

    public static String servicio(String nombre) {
        return firmar(claims(nombre, "SERVICE").build());
    }

    private static JwtClaimsSet.Builder claims(String emisor, String rol) {
        Instant ahora = Instant.now();
        return JwtClaimsSet.builder()
                .issuer(emisor)
                .subject("101")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(60))
                .claim("roles", List.of(rol));
    }

    private static String firmar(JwtClaimsSet claims) {
        SecretKeySpec clave = new SecretKeySpec(
                SECRETO.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave))
                .encode(JwtEncoderParameters.from(
                        JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }
}
