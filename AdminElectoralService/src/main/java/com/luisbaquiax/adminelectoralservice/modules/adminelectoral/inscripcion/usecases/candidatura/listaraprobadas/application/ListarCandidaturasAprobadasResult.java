package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listaraprobadas.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaDetalle;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;

/** Lo público de una candidatura: sin CUI ni documentos. */
public record ListarCandidaturasAprobadasResult(
        long id,
        String nombre,
        Cargo cargo,
        String municipio,
        Postulante partido,
        long fotografiaId) {

    public record Postulante(long id, String nombre, String siglas) {
    }

    static ListarCandidaturasAprobadasResult desde(CandidaturaDetalle detalle) {
        Candidatura candidatura = detalle.candidatura();
        Partido partido = detalle.partido();
        return new ListarCandidaturasAprobadasResult(
                candidatura.id(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                new Postulante(partido.id(), partido.nombre(), partido.siglas()),
                candidatura.fotografiaId());
    }
}
