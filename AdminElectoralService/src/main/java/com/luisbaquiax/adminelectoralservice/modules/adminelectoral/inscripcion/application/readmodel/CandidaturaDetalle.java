package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.util.List;

public record CandidaturaDetalle(
        Candidatura candidatura,
        Partido partido,
        String eleccion,
        List<Revision> historial) {
}
