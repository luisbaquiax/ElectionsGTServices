package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;

/** Candidatura con los datos de su partido que aparecen en la papeleta. */
public record CandidaturaInscrita(
        long id,
        Cargo cargo,
        String municipio,
        String nombre,
        String partido,
        String siglas,
        long fotografiaId) {
}
