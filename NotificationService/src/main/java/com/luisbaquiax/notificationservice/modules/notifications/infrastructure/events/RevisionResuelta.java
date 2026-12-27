package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.notificationservice.modules.notifications.domain.models.TipoNotificacion;

import java.time.Instant;

/** Lo publica AdminElectoralService. */
record RevisionResuelta(
        TipoNotificacion tramite,
        long solicitudId,
        String nombre,
        String representante,
        String estado,
        String motivo,
        Instant revisadaEn) {

    static final TipoEvento<RevisionResuelta> TIPO = new TipoEvento<>(
            "RevisionResuelta",
            1,
            "adminelectoral.revision.resuelta",
            RevisionResuelta.class);
}
