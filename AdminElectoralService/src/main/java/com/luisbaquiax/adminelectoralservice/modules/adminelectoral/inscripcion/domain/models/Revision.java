package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

import java.time.Instant;

/** Entrada del historial. El estado anterior es nulo en una solicitud nueva. */
public record Revision(
        EstadoSolicitud anterior,
        EstadoSolicitud nuevo,
        String motivo,
        long usuarioId,
        Instant fecha) {
}
