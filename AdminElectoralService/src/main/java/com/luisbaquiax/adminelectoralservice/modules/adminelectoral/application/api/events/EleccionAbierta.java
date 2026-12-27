package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import java.time.Instant;

/** Se guarda en el outbox dentro de la transacción que abre la elección. */
public record EleccionAbierta(long eleccionId, Instant abiertaEn) {

    public static final TipoEvento<EleccionAbierta> TIPO = new TipoEvento<>(
            "EleccionAbierta",
            1,
            "adminelectoral.eleccion.abierta",
            EleccionAbierta.class);
}
