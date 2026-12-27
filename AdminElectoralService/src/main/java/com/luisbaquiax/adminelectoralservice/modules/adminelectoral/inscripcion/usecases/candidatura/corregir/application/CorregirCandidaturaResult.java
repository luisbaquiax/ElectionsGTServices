package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.corregir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.CandidaturaDetalle;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Candidatura;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.time.Instant;
import java.util.List;

/** Candidatura corregida, de nuevo PENDIENTE, con su historial completo. */
public record CorregirCandidaturaResult(
        long id,
        String eleccion,
        Postulante partido,
        String cui,
        String nombre,
        Cargo cargo,
        String municipio,
        EstadoSolicitud estado,
        Instant creadaEn,
        Instant actualizadaEn,
        long version,
        List<Historial> historial) {

    public record Postulante(long id, String nombre, String siglas) {
    }

    /** @param anterior nulo en el envío inicial */
    public record Historial(
            EstadoSolicitud anterior,
            EstadoSolicitud nuevo,
            String motivo,
            long usuarioId,
            Instant fecha) {

        static List<Historial> desde(List<Revision> revisiones) {
            return revisiones.stream()
                    .map(revision -> new Historial(
                            revision.anterior(),
                            revision.nuevo(),
                            revision.motivo(),
                            revision.usuarioId(),
                            revision.fecha()))
                    .toList();
        }
    }

    static CorregirCandidaturaResult desde(CandidaturaDetalle detalle) {
        Candidatura candidatura = detalle.candidatura();
        Partido partido = detalle.partido();
        return new CorregirCandidaturaResult(
                candidatura.id(),
                detalle.eleccion(),
                new Postulante(partido.id(), partido.nombre(), partido.siglas()),
                candidatura.ciudadano().valor(),
                candidatura.nombre(),
                candidatura.cargo(),
                candidatura.municipio(),
                candidatura.estado(),
                candidatura.creadaEn(),
                candidatura.actualizadaEn(),
                candidatura.version(),
                Historial.desde(detalle.historial()));
    }
}
