package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.http;

import java.time.OffsetDateTime;

/** No incluye el id de la papeleta ni las selecciones. */
record EmitirVotoResponse(String eleccion, OffsetDateTime aceptadoEn) {
}
