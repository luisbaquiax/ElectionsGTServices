package com.luisbaquiax.users.modules.users.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Se guarda en el outbox junto con la cuenta. Es el contrato con quienes lo consumen. */
public record CuentaRegistrada(long usuarioId, String correo, Instant registradaEn) {

    public static final TipoEvento<CuentaRegistrada> TIPO = new TipoEvento<>(
            "CuentaRegistrada",
            1,
            "users.cuenta.registrada",
            CuentaRegistrada.class);

    /** Omite el correo para que no llegue a los logs. */
    @Override
    public String toString() {
        return "CuentaRegistrada[usuarioId=" + usuarioId + "]";
    }
}
