package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.Cargo;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.application.api.enums.EstadoSolicitud;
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

    public Candidatura revisar(EstadoSolicitud destino, Instant ahora) {
        FlujoRevision.exigirRevisable(estado, destino);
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
