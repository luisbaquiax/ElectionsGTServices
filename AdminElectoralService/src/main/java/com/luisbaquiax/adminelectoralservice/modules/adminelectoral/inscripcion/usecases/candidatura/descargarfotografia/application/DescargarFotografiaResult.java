package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;

public record DescargarFotografiaResult(
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {

    static DescargarFotografiaResult desde(ArchivoContenido archivo) {
        return new DescargarFotografiaResult(
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.contenido());
    }
}
