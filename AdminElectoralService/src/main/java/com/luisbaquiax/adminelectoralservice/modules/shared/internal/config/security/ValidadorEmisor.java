package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.security;

import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.security.PropiedadesJwt;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Duration;
import java.util.List;

/**
 * Distingue los tokens de usuario de los de servicio:
 * <ul>
 *   <li>los de usuario los emite Users y nunca llevan el rol {@code SERVICE};
 *   <li>los de servicio los firma quien llama, debe estar autorizado, solo llevan el rol
 *       {@code SERVICE} y duran poco.
 * </ul>
 */
@RequiredArgsConstructor
class ValidadorEmisor implements OAuth2TokenValidator<Jwt> {

    static final String ROL_SERVICIO = "SERVICE";

    private static final Duration VIGENCIA_MAXIMA_SERVICIO = Duration.ofMinutes(5);
    private static final OAuth2Error ERROR =
            new OAuth2Error("invalid_token", "El emisor del token no es válido", null);

    private final PropiedadesJwt propiedades;

    @Override
    public OAuth2TokenValidatorResult validate(Jwt token) {
        String emisor = token.getClaimAsString("iss");
        List<String> roles = token.getClaimAsStringList("roles");
        if (emisor == null || roles == null || token.getExpiresAt() == null)
            return OAuth2TokenValidatorResult.failure(ERROR);

        boolean valido = emisor.equals(propiedades.emisor())
                ? !roles.contains(ROL_SERVICIO)
                : esDeServicio(token, emisor, roles);
        return valido
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(ERROR);
    }

    private boolean esDeServicio(Jwt token, String emisor, List<String> roles) {
        return propiedades.serviciosAutorizados().contains(emisor)
                && roles.equals(List.of(ROL_SERVICIO))
                && token.getIssuedAt() != null
                && Duration.between(token.getIssuedAt(), token.getExpiresAt())
                        .compareTo(VIGENCIA_MAXIMA_SERVICIO) <= 0;
    }
}
