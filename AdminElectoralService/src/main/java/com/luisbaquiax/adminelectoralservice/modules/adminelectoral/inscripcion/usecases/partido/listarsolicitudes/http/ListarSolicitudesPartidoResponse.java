package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

import java.time.OffsetDateTime;
import java.util.List;

/** Solo para el representante, los revisores y el administrador. Fechas en hora de Guatemala. */
record ListarSolicitudesPartidoResponse(
        long id,
        String eleccion,
        String nombre,
        String siglas,
        String telefono,
        String representante,
        EstadoSolicitud estado,
        String logotipo,
        String documento,
        OffsetDateTime creadoEn,
        OffsetDateTime actualizadoEn,
        long version,
        List<Historial> historial) {

    /** {@code usuarioId} es el id de la cuenta que actuó. */
    record Historial(
            EstadoSolicitud anterior,
            EstadoSolicitud nuevo,
            String motivo,
            long usuarioId,
            OffsetDateTime fecha) {
    }
}
