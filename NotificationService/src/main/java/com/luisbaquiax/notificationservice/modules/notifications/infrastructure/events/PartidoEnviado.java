package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Lo publica AdminElectoralService. */
record PartidoEnviado(
        long partidoId,
        String nombre,
        String siglas,
        String representante,
        String anterior,
        Instant enviadoEn) {

    static final TipoEvento<PartidoEnviado> TIPO = new TipoEvento<>(
            "PartidoEnviado",
            1,
            "adminelectoral.partido.enviado",
            PartidoEnviado.class);
}
