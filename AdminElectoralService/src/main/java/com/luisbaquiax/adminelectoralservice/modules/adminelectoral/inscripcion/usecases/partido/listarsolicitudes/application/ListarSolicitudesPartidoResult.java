package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.application;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.application.readmodel.PartidoDetalle;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Partido;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models.Revision;

import java.time.Instant;
import java.util.List;

/** Una solicitud de partido con su historial. */
public record ListarSolicitudesPartidoResult(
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

    static ListarSolicitudesPartidoResult desde(PartidoDetalle detalle) {
        Partido partido = detalle.partido();
        return new ListarSolicitudesPartidoResult(
                partido.id(),
                detalle.eleccion(),
                partido.nombre(),
                partido.siglas(),
                partido.telefono(),
                partido.representante().valor(),
                partido.estado(),
                partido.creadoEn(),
                partido.actualizadoEn(),
                partido.version(),
                Historial.desde(detalle.historial()));
    }
}
