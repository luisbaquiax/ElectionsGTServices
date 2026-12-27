package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.ConflictException;

/** Solo los resultados definitivos se exportan. */
public class PdfNotAvailableException extends ConflictException {

    public static final String CODE = "pdf-no-disponible";

    public PdfNotAvailableException() {
        super(CODE, "El PDF está disponible cuando los resultados son definitivos.");
    }
}
