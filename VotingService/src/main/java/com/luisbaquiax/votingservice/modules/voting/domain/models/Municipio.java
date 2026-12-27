package com.luisbaquiax.votingservice.modules.voting.domain.models;

/** Municipio con centros de votación. Los nombres se usan en el PDF. */
public record Municipio(
        String codigo,
        String nombre,
        String departamento,
        String nombreDepartamento) {
}
