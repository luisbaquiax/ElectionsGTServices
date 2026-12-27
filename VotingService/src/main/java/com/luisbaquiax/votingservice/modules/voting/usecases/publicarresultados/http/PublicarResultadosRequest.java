package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.http;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

record PublicarResultadosRequest(
        @NotNull(message = "El estado es obligatorio.")
        @Pattern(regexp = "PRELIMINAR|DEFINITIVO", message = "Use PRELIMINAR o DEFINITIVO.")
        String estado) {
}
