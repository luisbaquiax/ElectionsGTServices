package com.luisbaquiax.adminelectoralservice.modules.files.application.api;

public record ArchivoContenido(
        long id,
        String nombreOriginal,
        String tipoContenido,
        byte[] contenido) {
}
