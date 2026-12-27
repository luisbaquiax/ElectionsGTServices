package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;
import com.luisbaquiax.votingservice.modules.voting.domain.models.EstadoPublicacion;

/** Los resultados solo avanzan un paso: primero PRELIMINAR y después DEFINITIVO. */
public class PublicationNotAllowedException extends ConflictException {

    public static final String CODE = "publicacion-no-permitida";

    public PublicationNotAllowedException(EstadoPublicacion destino, EstadoPublicacion actual) {
        super(
                CODE,
                "No se puede publicar " + destino + " con los resultados en "
                        + actual + ".");
    }
}
