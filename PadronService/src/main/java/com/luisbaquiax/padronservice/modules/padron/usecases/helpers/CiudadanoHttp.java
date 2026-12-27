package com.luisbaquiax.padronservice.modules.padron.usecases.helpers;

import com.luisbaquiax.padronservice.modules.padron.domain.exceptions.InvalidTokenException;
import com.luisbaquiax.padronservice.modules.shared.Cui;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Obtiene al ciudadano del token; nunca del cuerpo ni de la URL. */
public final class CiudadanoHttp {

    private CiudadanoHttp() {
    }

    public static Cui desde(JwtAuthenticationToken autenticacion) {
        String cui = autenticacion.getToken().getClaimAsString("cui");
        if (cui == null)
            throw new InvalidTokenException();
        return new Cui(cui);
    }
}
