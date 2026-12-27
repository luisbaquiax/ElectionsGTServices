package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.RequestNotEditableException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.ReviewNotAllowedException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.ReviewReasonRequiredException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.StaleRequestVersionException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;

/** Reglas de revisión comunes a partidos y candidaturas. */
public final class FlujoRevision {

    private FlujoRevision() {
    }

    /** Solo una solicitud observada puede corregirse. */
    public static void exigirEditable(EstadoSolicitud actual) {
        if (actual != EstadoSolicitud.OBSERVADO)
            throw new RequestNotEditableException(actual);
    }

    public static void exigirRevisable(EstadoSolicitud actual, EstadoSolicitud destino) {
        if (actual != EstadoSolicitud.PENDIENTE || destino == EstadoSolicitud.PENDIENTE)
            throw new ReviewNotAllowedException(actual, destino);
    }

    /** Evita resolver o corregir sobre datos distintos de los que se consultaron. */
    public static void exigirVersion(long actual, long leida) {
        if (actual != leida)
            throw new StaleRequestVersionException();
    }

    public static void exigirMotivo(EstadoSolicitud destino, String motivo) {
        boolean obligatorio = destino == EstadoSolicitud.OBSERVADO
                || destino == EstadoSolicitud.RECHAZADO;
        if (obligatorio && (motivo == null || motivo.isBlank()))
            throw new ReviewReasonRequiredException();
    }
}
