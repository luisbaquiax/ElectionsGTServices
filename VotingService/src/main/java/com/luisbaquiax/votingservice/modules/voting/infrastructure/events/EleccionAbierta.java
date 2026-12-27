package com.luisbaquiax.votingservice.modules.voting.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

/** La publica AdminElectoralService. Solo declara los campos que se usan aquí. */
record EleccionAbierta(long eleccionId) {

    static final TipoEvento<EleccionAbierta> TIPO = new TipoEvento<>(
            "EleccionAbierta",
            1,
            "adminelectoral.eleccion.abierta",
            EleccionAbierta.class);
}
