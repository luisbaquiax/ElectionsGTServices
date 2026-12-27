package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.http;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/** Las fechas van en hora de Guatemala. */
record ListarEjecucionesResponse(
        UUID id,
        String ciudadano,
        String estado,
        String paso,
        Long mesaId,
        String codigo,
        String motivo,
        int intentos,
        OffsetDateTime proximoIntentoEn,
        String traceId,
        OffsetDateTime iniciadaEn,
        OffsetDateTime finalizadaEn,
        List<Paso> pasos) {

    record Paso(String paso, String resultado, String detalle, OffsetDateTime ocurridoEn) {
    }
}
