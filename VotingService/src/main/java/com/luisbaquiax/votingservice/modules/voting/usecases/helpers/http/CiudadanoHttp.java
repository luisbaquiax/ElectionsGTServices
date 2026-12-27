package com.luisbaquiax.votingservice.modules.voting.usecases.helpers.http;

import com.luisbaquiax.votingservice.modules.shared.Cui;
import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.InvalidTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Obtiene el CUI del token; nunca del cuerpo ni de la URL. */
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
