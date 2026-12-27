package com.luisbaquiax.padronservice.modules.padron.infrastructure.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** La publica AdminElectoralService. Solo declara los campos que se usan aquí. */
record EleccionProgramada(
        long eleccionId,
        String codigo,
        String nombre,
        Instant limiteEmpadronamiento,
        Instant inicioJornada) {

    static final TipoEvento<EleccionProgramada> TIPO = new TipoEvento<>(
            "EleccionProgramada",
            1,
            "adminelectoral.eleccion.programada",
            EleccionProgramada.class);
}
