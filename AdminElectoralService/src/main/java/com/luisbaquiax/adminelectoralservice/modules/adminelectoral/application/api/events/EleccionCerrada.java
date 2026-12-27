package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;

import java.time.Instant;

/** Se guarda en el outbox dentro de la transacción que cierra la elección. Inicia el escrutinio. */
public record EleccionCerrada(long eleccionId, Instant cerradaEn) {

    public static final TipoEvento<EleccionCerrada> TIPO = new TipoEvento<>(
            "EleccionCerrada",
            1,
            "adminelectoral.eleccion.cerrada",
            EleccionCerrada.class);
}
