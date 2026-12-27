package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.time.Instant;
import java.util.List;

/** Partido corregido, de nuevo PENDIENTE, con su historial completo. */
public record CorregirPartidoResult(
        long id,
        String eleccion,
        String nombre,
        String siglas,
        String telefono,
        String representante,
        EstadoSolicitud estado,
        Instant creadoEn,
        Instant actualizadoEn,
        long version,
        List<Historial> historial) {

    /** @param anterior nulo en el envío inicial */
    public record Historial(
            EstadoSolicitud anterior,
            EstadoSolicitud nuevo,
            String motivo,
            long usuarioId,
            Instant fecha) {
    }

    static CorregirPartidoResult desde(
            Partido partido,
            String eleccion,
            List<Revision> historial) {
        return new CorregirPartidoResult(
                partido.id(),
                eleccion,
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante().valor(),
                partido.estado(),
                partido.creadoEn(),
                partido.actualizadoEn(),
                partido.version(),
                historial.stream()
                        .map(revision -> new Historial(
                                revision.anterior(),
                                revision.nuevo(),
                                revision.motivo(),
                                revision.usuarioId(),
                                revision.fecha()))
                        .toList());
    }
}
