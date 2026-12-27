package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.infrastructure.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.domain.exceptions.InvalidTokenException;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/** Obtiene al solicitante del token; nunca del cuerpo ni de la URL. */
public final class SolicitanteHttp {

    private static final String ROL_CIUDADANO = "ROLE_CIUDADANO";

    private SolicitanteHttp() {
    }

    public static Solicitante desde(JwtAuthenticationToken autenticacion) {
        boolean ciudadano = autenticacion.getAuthorities().stream()
                .anyMatch(rol -> ROL_CIUDADANO.equals(rol.getAuthority()));
        String cui = autenticacion.getToken().getClaimAsString("cui");
        // Sin CUI no se podrían limitar sus solicitudes.
        if (ciudadano && cui == null)
            throw new InvalidTokenException();
        return new Solicitante(
                Long.parseLong(autenticacion.getToken().getSubject()),
                ciudadano ? new Cui(cui) : null,
                !ciudadano);
    }
}
