package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Lo publica AdminElectoralService. */
record CandidaturaEnviada(
        long candidaturaId,
        String nombre,
        String cargo,
        String municipio,
        String representante,
        String anterior,
        Instant enviadaEn) {

    static final TipoEvento<CandidaturaEnviada> TIPO = new TipoEvento<>(
            "CandidaturaEnviada",
            1,
            "adminelectoral.candidatura.enviada",
            CandidaturaEnviada.class);
}
