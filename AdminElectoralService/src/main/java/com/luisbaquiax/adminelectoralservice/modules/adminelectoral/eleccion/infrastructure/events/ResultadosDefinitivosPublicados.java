package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

/** Lo publica VotingService. Solo declara los campos que se usan aquí. */
record ResultadosDefinitivosPublicados(long eleccionId) {

    static final TipoEvento<ResultadosDefinitivosPublicados> TIPO = new TipoEvento<>(
            "ResultadosDefinitivosPublicados",
            1,
            "voting.resultados.publicados",
            ResultadosDefinitivosPublicados.class);
}
