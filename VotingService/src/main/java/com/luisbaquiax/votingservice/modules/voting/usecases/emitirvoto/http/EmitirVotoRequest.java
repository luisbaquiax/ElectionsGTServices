package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.http;

import com.luisbaquiax.votingservice.modules.voting.domain.models.Cargo;

import java.util.List;

/**
 * Una selección por cargo. No usa Bean Validation: el caso de uso comprueba antes si el
 * ciudadano ya votó, para que todo reintento responda lo mismo.
 */
record EmitirVotoRequest(List<SeleccionRequest> selecciones) {

    /** Se envía {@code candidaturaId} o {@code votoEnBlanco: true}, no ambos. */
    record SeleccionRequest(Cargo cargo, Long candidaturaId, Boolean votoEnBlanco) {

        @Override
        public String toString() {
            return "SeleccionRequest[oculta]";
        }
    }

    /** Spring escribe el cuerpo en el log con nivel DEBUG. */
    @Override
    public String toString() {
        return "EmitirVotoRequest[oculto]";
    }
}
