package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.exceptions.MunicipalityMismatchException;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.services.FlujoRevision;
import com.luisbaquiax.adminelectoralservice.modules.shared.Cui;

import java.time.Instant;

/**
 * El id es nulo hasta guardarla. Los cambios devuelven una copia.
 *
 * @param nombre    nombre del candidato según RENAP al inscribir o corregir
 * @param municipio nulo en PRESIDENCIA
 */
public record Candidatura(
        Long id,
        long eleccionId,
        long partidoId,
        Cui ciudadano,
        String nombre,
        Cargo cargo,
        String municipio,
        long fotografiaId,
        long documentoId,
        EstadoSolicitud estado,
        long version,
        Instant creadaEn,
        Instant actualizadaEn) {

    public Candidatura {
        exigirMunicipioSegunCargo(cargo, municipio);
    }

    /** Una solicitud nueva siempre comienza PENDIENTE. */
    public static Candidatura inscribir(
            long eleccionId,
            long partidoId,
            Cui ciudadano,
            String nombre,
            Cargo cargo,
            String municipio,
            long fotografiaId,
            long documentoId,
            Instant ahora) {

        return new Candidatura(
                null,
                eleccionId,
                partidoId,
                ciudadano,
                nombre,
                cargo,
                municipio,
                fotografiaId,
                documentoId,
                EstadoSolicitud.PENDIENTE,
                0,
                ahora,
                ahora);
    }

    /**
     * Una alcaldía lleva municipio; la presidencia, no. El constructor siempre lo comprueba; es
     * público para rechazar la solicitud antes de consultar RENAP y subir archivos.
     */
    public static void exigirMunicipioSegunCargo(Cargo cargo, String municipio) {
        boolean requerido = cargo == Cargo.ALCALDIA;
        if (requerido != (municipio != null))
            throw new MunicipalityMismatchException(requerido
                    ? "Debe indicar el municipio de la alcaldía."
                    : "La candidatura a presidencia no lleva municipio.");
    }

    /** Vuelve a PENDIENTE. */
    public Candidatura corregir(
            Cui nuevoCiudadano,
            String nuevoNombre,
            Cargo nuevoCargo,
            String nuevoMunicipio,
            long nuevaFotografiaId,
            long nuevoDocumentoId,
            Instant ahora) {

        FlujoRevision.exigirEditable(estado);
        return new Candidatura(
                id,
                eleccionId,
                partidoId,
                nuevoCiudadano,
                nuevoNombre,
                nuevoCargo,
                nuevoMunicipio,
                nuevaFotografiaId,
                nuevoDocumentoId,
                EstadoSolicitud.PENDIENTE,
                version,
                creadaEn,
                ahora);
    }

    /** Observar o rechazar exige un motivo, y solo se resuelve la versión que se consultó. */
    public Candidatura revisar(
            EstadoSolicitud destino,
            String motivo,
            long versionLeida,
            Instant ahora) {

        FlujoRevision.exigirMotivo(destino, motivo);
        FlujoRevision.exigirRevisable(estado, destino);
        FlujoRevision.exigirVersion(version, versionLeida);
        return new Candidatura(
                id,
                eleccionId,
                partidoId,
                ciudadano,
                nombre,
                cargo,
                municipio,
                fotografiaId,
                documentoId,
                destino,
                version,
                creadaEn,
                ahora);
    }
}
