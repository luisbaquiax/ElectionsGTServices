package com.luisbaquiax.padronservice.modules.padron.domain.exceptions;

import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.shared.application.api.errors.ExternalServiceException;

/** Fallo provocado para mostrar la compensación. Solo se lanza con el perfil "demo". */
public class DemonstrationFailureException extends ExternalServiceException {

    public static final String CODE = "fallo-de-demostracion";

    public DemonstrationFailureException() {
        super(CODE, "Fallo provocado: el registro en el padrón no se completó.", null, null);
    }
}
