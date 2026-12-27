package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.inscribir.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.time.Instant;
import java.util.List;

/** Partido recién inscrito; su historial tiene solo el envío. */
public record InscribirPartidoResult(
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

    /** @param anterior nulo en una solicitud nueva */
    public record Historial(
            EstadoSolicitud anterior,
            EstadoSolicitud nuevo,
            String motivo,
            long usuarioId,
            Instant fecha) {
    }

    static InscribirPartidoResult desde(Partido partido, String eleccion, Revision envio) {
        return new InscribirPartidoResult(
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
                List.of(new Historial(
                        envio.anterior(),
                        envio.nuevo(),
                        envio.motivo(),
                        envio.usuarioId(),
                        envio.fecha())));
    }
}
