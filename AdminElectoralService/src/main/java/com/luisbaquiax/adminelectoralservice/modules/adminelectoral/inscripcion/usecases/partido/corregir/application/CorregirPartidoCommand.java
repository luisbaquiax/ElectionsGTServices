package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;

/**
 * Datos para corregir un partido observado.
 *
 * @param version       versión que consultó el representante
 * @param logotipo      nulo para conservar el actual
 * @param documentacion nulo para conservar la actual
 */
public record CorregirPartidoCommand(
        long partidoId,
        long version,
        String nombre,
        String siglas,
        String telefono,
        ArchivoSubido logotipo,
        ArchivoSubido documentacion,
        Solicitante solicitante) {

    public CorregirPartidoCommand {
        nombre = nombre.strip();
        siglas = siglas.strip();
    }
}
