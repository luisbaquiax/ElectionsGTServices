package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.CandidateIsRepresentativeException;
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

    /** Una solicitud nueva siempre comienza PENDIENTE. */
    public static Partido inscribir(
            long eleccionId,
            String nombre,
            String siglas,
            String telefono,
            Cui representante,
            long logotipoId,
            long documentacionId,
            Instant ahora) {

        return new Partido(
                null,
                eleccionId,
                nombre,
                siglas,
                telefono,
                representante,
                logotipoId,
                documentacionId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora);
    }

    /** El representante no puede ser candidato de su propio partido. */
    public void exigirCandidatoDistinto(Cui candidato) {
        if (candidato.equals(representante))
            throw new CandidateIsRepresentativeException();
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

    /** Observar o rechazar exige un motivo, y solo se resuelve la versión que se consultó. */
    public Partido revisar(
            EstadoSolicitud destino,
            String motivo,
            long versionLeida,
            Instant ahora) {

        FlujoRevision.exigirMotivo(destino, motivo);
        FlujoRevision.exigirRevisable(estado, destino);
        FlujoRevision.exigirVersion(version, versionLeida);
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
