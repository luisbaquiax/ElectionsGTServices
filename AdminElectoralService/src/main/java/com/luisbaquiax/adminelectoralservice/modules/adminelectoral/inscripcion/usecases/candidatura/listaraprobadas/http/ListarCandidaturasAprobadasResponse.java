package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;

/** Lo que ve cualquier persona: sin CUI ni documentos. */
record ListarCandidaturasAprobadasResponse(
        long id,
        String nombre,
        Cargo cargo,
        String municipio,
        Postulante partido,
        String fotografia) {

    record Postulante(long id, String nombre, String siglas) {
    }
}
