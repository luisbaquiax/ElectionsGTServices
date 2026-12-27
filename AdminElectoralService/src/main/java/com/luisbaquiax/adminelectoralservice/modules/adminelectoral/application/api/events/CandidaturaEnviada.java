package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

import java.time.Instant;

/**
 * Se guarda en el outbox dentro de la transacción que inscribe o corrige una candidatura, que queda
 * PENDIENTE.
 *
 * @param nombre        nombre del candidato
 * @param municipio     código de RENAP; nulo para presidencia
 * @param representante CUI de a quien se notifica
 * @param anterior      nulo si es una solicitud nueva
 */
public record CandidaturaEnviada(
        long candidaturaId,
        String nombre,
        Cargo cargo,
        String municipio,
        String representante,
        EstadoSolicitud anterior,
        Instant enviadaEn) {

    public static final TipoEvento<CandidaturaEnviada> TIPO = new TipoEvento<>(
            "CandidaturaEnviada",
            1,
            "adminelectoral.candidatura.enviada",
            CandidaturaEnviada.class);

    /** Omite al candidato y al representante para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "CandidaturaEnviada[candidaturaId=" + candidaturaId
                + ", anterior=" + anterior + "]";
    }
}
