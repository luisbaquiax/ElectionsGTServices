package com.luisbaquiax.notificationservice.modules.shared.internal.config.clientes;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Firma la credencial con que este servicio llama a otros. Se identifica en {@code iss} y
 * {@code sub}, lleva el rol {@code SERVICE} y expira pronto. No depende de un usuario, así que
 * también sirve en compensaciones y consumidores de eventos.
 */
@Component
@RequiredArgsConstructor
public class TokenServicio {

    private final JwtEncoder codificador;
    private final PropiedadesClientes propiedades;

    @Value("${spring.application.name}")
    private String servicio;

    public String emitir() {
        // Hora real, no el reloj inyectable: quien recibe el token valida con la suya.
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(servicio)
                .subject(servicio)
                .issuedAt(ahora)
                .expiresAt(ahora.plus(propiedades.vigenciaToken()))
                .claim("roles", List.of("SERVICE"))
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return codificador.encode(JwtEncoderParameters.from(cabecera, claims)).getTokenValue();
    }
}
