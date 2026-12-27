package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Lo publica Users. */
record CuentaRegistrada(long usuarioId, String correo, Instant registradaEn) {

    static final TipoEvento<CuentaRegistrada> TIPO = new TipoEvento<>(
            "CuentaRegistrada",
            1,
            "users.cuenta.registrada",
            CuentaRegistrada.class);
}
