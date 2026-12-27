package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;

public record DescargarLogotipoResult(
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {

    static DescargarLogotipoResult desde(ArchivoContenido archivo) {
        return new DescargarLogotipoResult(
                archivo.nombreOriginal(),
                archivo.tipoContenido(),
                archivo.contenido());
    }
}
