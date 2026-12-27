package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

/**
 * Datos para corregir una candidatura observada.
 *
 * @param version    versión que consultó el representante
 * @param municipio  nulo en PRESIDENCIA
 * @param fotografia nulo para conservar la actual
 * @param documento  nulo para conservar el actual
 */
public record CorregirCandidaturaCommand(
        long candidaturaId,
        long version,
        Cui ciudadano,
        Cargo cargo,
        String municipio,
        ArchivoSubido fotografia,
        ArchivoSubido documento,
        Solicitante solicitante) {
}
