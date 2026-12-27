package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.shared.Cui;

import java.time.Instant;

/** Quién votó y en qué mesa. Nunca qué votó. */
public record Participacion(long eleccionId, Cui ciudadano, long mesaId, Instant votadoEn) {

    @Override
    public String toString() {
        return "Participacion[eleccionId=" + eleccionId + "]";
    }
}
