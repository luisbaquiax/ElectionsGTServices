package com.luisbaquiax.adminelectoralservice.modules.files.domain.models;

import com.luisbaquiax.adminelectoralservice.modules.files.domain.exceptions.FileNotPublishableException;

import java.time.Instant;

/** Metadatos de un archivo. El id es nulo hasta guardarlos. */
public record Archivo(
        Long id,
        String bucket,
        String clave,
        String nombreOriginal,
        String tipoContenido,
        long bytes,
        Visibilidad visibilidad,
        long usuarioId,
        Instant creadoEn) {

    public boolean esPublico() {
        return visibilidad == Visibilidad.PUBLIC;
    }

    /** Solo las imágenes pueden ser públicas. */
    public Archivo publicar() {
        if (!tipoContenido.startsWith("image/"))
            throw new FileNotPublishableException();
        return new Archivo(
                id,
                bucket,
                clave,
                nombreOriginal,
                tipoContenido,
                bytes,
                Visibilidad.PUBLIC,
                usuarioId,
                creadoEn);
    }
}
