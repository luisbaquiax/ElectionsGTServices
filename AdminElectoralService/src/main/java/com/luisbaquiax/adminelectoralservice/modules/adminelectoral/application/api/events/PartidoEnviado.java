package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.events;

import com.luisbaquiax.electionsgt.eventos.contrato.TipoEvento;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

import java.time.Instant;

/**
 * Se guarda en el outbox dentro de la transacción que inscribe o corrige un partido, que queda
 * PENDIENTE.
 *
 * @param representante CUI de a quien se notifica
 * @param anterior      nulo si es una solicitud nueva
 */
public record PartidoEnviado(
        long partidoId,
        String nombre,
        String siglas,
        String representante,
        EstadoSolicitud anterior,
        Instant enviadoEn) {

    public static final TipoEvento<PartidoEnviado> TIPO = new TipoEvento<>(
            "PartidoEnviado",
            1,
            "adminelectoral.partido.enviado",
            PartidoEnviado.class);

    /** Omite el nombre y al representante para que no lleguen a los logs. */
    @Override
    public String toString() {
        return "PartidoEnviado[partidoId=" + partidoId + ", anterior=" + anterior + "]";
    }
}
