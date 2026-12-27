package com.luisbaquiax.padronservice.modules.padron.domain.models;

import java.time.Instant;

/**
 * Entrada del historial de una SAGA. El id es nulo hasta guardarla.
 *
 * @param detalle código del fallo, sin datos personales; nulo si fue exitoso
 */
public record PasoEjecutado(
        Long id,
        PasoSaga paso,
        ResultadoPaso resultado,
        String detalle,
        Instant ocurridoEn) {
}
