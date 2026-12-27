package com.luisbaquiax.padronservice.modules.padron.domain.models;

import com.luisbaquiax.padronservice.modules.shared.Cui;

import java.time.Instant;
import java.util.UUID;

/**
 * Conserva el municipio y la habilitación verificados en RENAP. El id es nulo hasta guardarlo.
 *
 * @param verificadoEn cuándo respondió RENAP
 */
public record Empadronamiento(
        Long id,
        UUID sagaId,
        long eleccionId,
        Cui ciudadano,
        MesaReservada mesa,
        String departamento,
        String municipio,
        boolean habilitado,
        Instant verificadoEn,
        Instant registradoEn) {
}
