package com.luisbaquiax.votingservice.modules.voting.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/**
 * Se guarda en el outbox en la transacción que publica los definitivos. AdminElectoralService lo
 * consume para llevar la elección a PUBLICADA.
 */
public record ResultadosDefinitivosPublicados(long eleccionId, Instant publicadosEn) {

    public static final TipoEvento<ResultadosDefinitivosPublicados> TIPO = new TipoEvento<>(
            "ResultadosDefinitivosPublicados",
            1,
            "voting.resultados.publicados",
            ResultadosDefinitivosPublicados.class);
}
