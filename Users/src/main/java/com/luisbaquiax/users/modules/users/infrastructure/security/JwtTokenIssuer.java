package com.luisbaquiax.users.modules.users.infrastructure.security;

import com.luisbaquiax.users.modules.shared.application.api.security.PropiedadesJwt;
import com.luisbaquiax.users.modules.users.application.port.out.ITokenIssuer;
import com.luisbaquiax.users.modules.users.domain.models.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Emite el JWT propio: {@code sub} es el id de la cuenta y {@code cui} solo va en ciudadanos. */
@Component
@RequiredArgsConstructor
class JwtTokenIssuer implements ITokenIssuer {

    private final JwtEncoder codificador;
    private final PropiedadesJwt propiedades;
    /** No se inyecta: la vigencia se valida con la hora real aunque se simule otra fecha. */
    private final Clock relojReal = Clock.systemUTC();

    @Override
    public TokenEmitido emitir(Usuario usuario) {
        // Los claims de fecha tienen precisión de segundos.
        Instant ahora = relojReal.instant().truncatedTo(ChronoUnit.SECONDS);
        Instant expiraEn = ahora.plus(propiedades.expiracion());

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(propiedades.emisor())
                .issuedAt(ahora)
                .expiresAt(expiraEn)
                .subject(usuario.id().toString())
                .claim("roles", List.of(usuario.rol().name()));
        if (usuario.cui() != null)
            claims.claim("cui", usuario.cui().valor());

        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = codificador
                .encode(JwtEncoderParameters.from(cabecera, claims.build()))
                .getTokenValue();
        return new TokenEmitido(token, expiraEn);
    }
}
