package com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.application;

import com.luisbaquiax.adminelectoralservice.modules.files.application.api.ArchivoContenido;

/** Sin el nombre original: puede contener datos personales. */
public record DescargarArchivoResult(String tipoContenido, byte[] contenido) {

    static DescargarArchivoResult desde(ArchivoContenido archivo) {
        return new DescargarArchivoResult(archivo.tipoContenido(), archivo.contenido());
    }
}
