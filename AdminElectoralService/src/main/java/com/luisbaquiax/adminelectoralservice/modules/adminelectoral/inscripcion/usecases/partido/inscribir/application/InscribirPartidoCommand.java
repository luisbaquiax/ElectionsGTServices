package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;

/** Datos para inscribir un partido; quien lo solicita queda como su representante. */
public record InscribirPartidoCommand(
        String codigoEleccion,
        String nombre,
        String siglas,
        String telefono,
        ArchivoSubido logotipo,
        ArchivoSubido documentacion,
        Solicitante solicitante) {

    public InscribirPartidoCommand {
        nombre = nombre.strip();
        siglas = siglas.strip();
    }
}
