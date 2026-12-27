package com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.http;

import com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.application.DescargarArchivoResult;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Traduce el resultado a la respuesta HTTP. */
final class DescargarArchivoHttpMapper {

    private DescargarArchivoHttpMapper() {
    }

    static ResponseEntity<byte[]> aResponse(DescargarArchivoResult result) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(result.tipoContenido()))
                .body(result.contenido());
    }
}
