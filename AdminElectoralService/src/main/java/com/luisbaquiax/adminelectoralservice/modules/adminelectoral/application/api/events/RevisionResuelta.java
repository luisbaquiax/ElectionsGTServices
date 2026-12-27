package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.TipoTramite;

import java.time.Instant;

/**
 * Se guarda en el outbox dentro de la transacción en la que un revisor resuelve una solicitud.
 *
 * @param nombre        nombre del partido o del candidato
 * @param representante CUI de a quien se notifica
 * @param motivo        nulo si se aprobó sin comentarios
 */
public record RevisionResuelta(
        TipoTramite tramite,
        long solicitudId,
        String nombre,
        String representante,
        EstadoSolicitud estado,
        String motivo,
        Instant revisadaEn) {

    public static final TipoEvento<RevisionResuelta> TIPO = new TipoEvento<>(
            "RevisionResuelta",
            1,
            "adminelectoral.revision.resuelta",
            RevisionResuelta.class);

    /** Omite el nombre y el motivo para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "RevisionResuelta[tramite=" + tramite + ", solicitudId=" + solicitudId
                + ", estado=" + estado + "]";
    }
}
