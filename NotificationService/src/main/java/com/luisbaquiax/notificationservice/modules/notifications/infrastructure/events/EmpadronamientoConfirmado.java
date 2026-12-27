package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Lo publica PadronService. Solo declara los campos que se usan aquí. */
record EmpadronamientoConfirmado(
        long empadronamientoId,
        String ciudadano,
        String eleccion,
        String centro,
        String direccion,
        String mesa,
        Instant registradoEn) {

    static final TipoEvento<EmpadronamientoConfirmado> TIPO = new TipoEvento<>(
            "EmpadronamientoConfirmado",
            1,
            "padron.empadronamiento.confirmado",
            EmpadronamientoConfirmado.class);
}
