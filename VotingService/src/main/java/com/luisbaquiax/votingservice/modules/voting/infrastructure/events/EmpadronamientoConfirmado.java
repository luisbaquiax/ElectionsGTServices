package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

/** Lo publica PadronService. Solo declara los campos que se usan aquí. */
record EmpadronamientoConfirmado(
        long eleccionId,
        String ciudadano,
        String municipio,
        long mesaId) {

    static final TipoEvento<EmpadronamientoConfirmado> TIPO = new TipoEvento<>(
            "EmpadronamientoConfirmado",
            1,
            "padron.empadronamiento.confirmado",
            EmpadronamientoConfirmado.class);

    /** Oculta el CUI para que no llegue a los logs. */
    @Override
    public String toString() {
        return "EmpadronamientoConfirmado[eleccionId=" + eleccionId + "]";
    }
}
