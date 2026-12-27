package com.luisbaquiax.votingservice.modules.voting.domain.models;

/** Compara las papeletas aceptadas con los votos contados de un cargo. */
public record TotalAmbito(
        Cargo cargo,
        Nivel nivel,
        String departamento,
        String municipio,
        long papeletas,
        long votos) {

    public boolean coincide() {
        return papeletas == votos;
    }
}
