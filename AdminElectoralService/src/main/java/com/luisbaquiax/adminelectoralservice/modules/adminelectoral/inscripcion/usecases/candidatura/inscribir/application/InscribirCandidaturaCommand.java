package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

/** @param municipio nulo en PRESIDENCIA */
public record InscribirCandidaturaCommand(
        String eleccion,
        Cui ciudadano,
        Cargo cargo,
        String municipio,
        ArchivoSubido fotografia,
        ArchivoSubido documento,
        Solicitante solicitante) {
}
