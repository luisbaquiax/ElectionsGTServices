package com.luisbaquiax.votingservice.modules.voting.domain.models;

import com.luisbaquiax.votingservice.modules.shared.Cui;

/** Ciudadano empadronado, con el municipio y la mesa que le asignó PadronService. */
public record Votante(Cui ciudadano, String municipio, long mesaId) {
}
