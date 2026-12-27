package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.listarsolicitudes.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

import java.time.OffsetDateTime;
import java.util.List;

/** Solo para el representante, los revisores y el administrador. Fechas en hora de Guatemala. */
record ListarSolicitudesCandidaturaResponse(
        long id,
        String eleccion,
        Postulante partido,
        String cui,
        String nombre,
        Cargo cargo,
        String municipio,
        EstadoSolicitud estado,
        String fotografia,
        String documento,
        OffsetDateTime creadaEn,
        OffsetDateTime actualizadaEn,
        long version,
        List<Historial> historial) {

    record Postulante(long id, String nombre, String siglas) {
    }

    /** {@code usuarioId} es el id de la cuenta que actuó. */
    record Historial(
            EstadoSolicitud anterior,
            EstadoSolicitud nuevo,
            String motivo,
            long usuarioId,
            OffsetDateTime fecha) {
    }
}
