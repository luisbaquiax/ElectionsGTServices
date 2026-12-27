package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.time.Instant;

/** El id es nulo hasta guardarlo. Los cambios devuelven una copia. */
public record Partido(
        Long id,
        long eleccionId,
        String nombre,
        String siglas,
        String telefono,
        Cui representante,
        long logotipoId,
        long documentacionId,
        EstadoSolicitud estado,
        long version,
        Instant creadoEn,
        Instant actualizadoEn) {

    public Partido {
        nombre = nombre.strip();
        siglas = siglas.strip();
    }

    /** Vuelve a PENDIENTE. */
    public Partido corregir(
            String nuevoNombre,
            String nuevasSiglas,
            String nuevoTelefono,
            long nuevoLogotipoId,
            long nuevaDocumentacionId,
            Instant ahora) {

        FlujoRevision.exigirEditable(estado);
        return new Partido(
                id,
                eleccionId,
                nuevoNombre,
                nuevasSiglas,
                nuevoTelefono,
                representante,
                nuevoLogotipoId,
                nuevaDocumentacionId,
                EstadoSolicitud.PENDIENTE,
                version,
                creadoEn,
                ahora);
    }

    public Partido revisar(EstadoSolicitud destino, Instant ahora) {
        FlujoRevision.exigirRevisable(estado, destino);
        return new Partido(
                id,
                eleccionId,
                nombre,
                siglas,
                telefono,
                representante,
                logotipoId,
                documentacionId,
                destino,
                version,
                creadoEn,
                ahora);
    }
}
