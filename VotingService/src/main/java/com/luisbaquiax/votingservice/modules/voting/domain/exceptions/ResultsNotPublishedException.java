package com.luisbaquiax.votingservice.modules.voting.domain.exceptions;

import com.luisbaquiax.votingservice.modules.shared.application.api.errors.NotFoundException;

/** Los resultados aún no son visibles. */
public class ResultsNotPublishedException extends NotFoundException {

    public static final String CODE = "resultados-no-publicados";

    public ResultsNotPublishedException() {
        super(CODE, "Los resultados aún no se publican.");
    }
}
