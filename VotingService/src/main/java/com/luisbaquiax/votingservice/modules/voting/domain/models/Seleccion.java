package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.voting.domain.exceptions.InvalidSelectionException;

/**
 * Opción elegida para un cargo.
 *
 * @param candidaturaId nulo si es voto en blanco
 */
public record Seleccion(Cargo cargo, Long candidaturaId) {

    /** Exige exactamente una opción: una candidatura o el voto en blanco. */
    public static Seleccion elegir(Cargo cargo, Long candidaturaId, boolean votoEnBlanco) {
        if (votoEnBlanco == (candidaturaId != null))
            throw new InvalidSelectionException();
        return new Seleccion(cargo, candidaturaId);
    }

    public boolean enBlanco() {
        return candidaturaId == null;
    }

    /** Oculta la opción para que no llegue a los logs. */
    @Override
    public String toString() {
        return "Seleccion[oculta]";
    }
}
