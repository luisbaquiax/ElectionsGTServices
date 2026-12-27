package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

/** La publica AdminElectoralService. Solo declara los campos que se usan aquí. */
record EleccionCerrada(long eleccionId) {

    static final TipoEvento<EleccionCerrada> TIPO = new TipoEvento<>(
            "EleccionCerrada",
            1,
            "adminelectoral.eleccion.cerrada",
            EleccionCerrada.class);
}
