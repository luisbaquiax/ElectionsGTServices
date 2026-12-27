package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.helpers.ArchivoSubido;
import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public final class ArchivoHttp {

    private ArchivoHttp() {
    }

    public static ArchivoSubido leer(MultipartFile archivo) {
        try {
            return new ArchivoSubido(archivo.getOriginalFilename(), archivo.getBytes());
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /** Devuelve nulo si no se envió. Un formulario puede mandar la parte vacía y sin nombre. */
    public static ArchivoSubido leerOpcional(MultipartFile archivo) {
        if (archivo == null)
            return null;
        String nombre = archivo.getOriginalFilename();
        return archivo.isEmpty() && (nombre == null || nombre.isBlank()) ? null : leer(archivo);
    }

    public static ResponseEntity<byte[]> descargar(ArchivoContenido archivo) {
        return descargar(archivo.nombreOriginal(), archivo.tipoContenido(), archivo.contenido());
    }

    public static ResponseEntity<byte[]> descargar(
            String nombreOriginal,
            String tipoContenido,
            byte[] contenido) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(tipoContenido))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(nombreOriginal, StandardCharsets.UTF_8)
                                .build()
                                .toString())
                .body(contenido);
    }
}
