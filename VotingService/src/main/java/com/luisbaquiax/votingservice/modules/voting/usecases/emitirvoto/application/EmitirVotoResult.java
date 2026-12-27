package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application;

import java.time.Instant;

/** No incluye el id de la papeleta ni las selecciones. */
public record EmitirVotoResult(String eleccion, Instant aceptadoEn) {
}
