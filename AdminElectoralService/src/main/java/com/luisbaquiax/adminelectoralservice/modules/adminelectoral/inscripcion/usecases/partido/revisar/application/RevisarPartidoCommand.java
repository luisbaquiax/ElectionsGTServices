package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.revisar.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.comun.application.Solicitante;

/**
 * Resolución de un revisor.
 *
 * @param motivo  obligatorio para observar o rechazar; vacío equivale a nulo
 * @param version versión que consultó el revisor
 */
public record RevisarPartidoCommand(
        long partidoId,
        EstadoSolicitud estado,
        String motivo,
        long version,
        Solicitante revisor) {

    public RevisarPartidoCommand {
        motivo = motivo == null || motivo.isBlank() ? null : motivo.strip();
    }
}
