package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application;

import com.luisbaquiax.padronservice.modules.padron.domain.models.EjecucionSaga;
import com.luisbaquiax.padronservice.modules.padron.domain.models.Fallo;
import com.luisbaquiax.padronservice.modules.padron.domain.models.PasoEjecutado;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Para seguir una ejecución no hace falta identificar al ciudadano: su CUI va enmascarado.
 *
 * @param intentos cuántas veces falló la liberación del lugar
 */
public record ListarEjecucionesResult(
        UUID id,
        String ciudadano,
        String estado,
        String paso,
        Long mesaId,
        String codigo,
        String motivo,
        int intentos,
        Instant proximoIntentoEn,
        String traceId,
        Instant iniciadaEn,
        Instant finalizadaEn,
        List<Paso> pasos) {

    public record Paso(String paso, String resultado, String detalle, Instant ocurridoEn) {
    }

    static ListarEjecucionesResult desde(EjecucionSaga saga) {
        Fallo fallo = saga.fallo();
        return new ListarEjecucionesResult(
                saga.id(),
                saga.ciudadano().enmascarado(),
                saga.estado().name(),
                saga.paso().name(),
                saga.mesaId(),
                fallo == null ? null : fallo.codigo(),
                fallo == null ? null : fallo.motivo(),
                saga.intentos(),
                saga.proximoIntentoEn(),
                saga.trazaId(),
                saga.iniciadaEn(),
                saga.finalizadaEn(),
                saga.pasos().stream().map(ListarEjecucionesResult::paso).toList());
    }

    private static Paso paso(PasoEjecutado ejecutado) {
        return new Paso(
                ejecutado.paso().name(),
                ejecutado.resultado().name(),
                ejecutado.detalle(),
                ejecutado.ocurridoEn());
    }
}
