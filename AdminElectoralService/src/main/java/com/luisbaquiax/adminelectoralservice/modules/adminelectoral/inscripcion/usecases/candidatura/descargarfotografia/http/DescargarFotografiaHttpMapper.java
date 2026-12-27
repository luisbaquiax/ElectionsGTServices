package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargarfotografia.application.DescargarFotografiaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import org.springframework.http.ResponseEntity;

/** Traduce el resultado a una descarga HTTP. */
final class DescargarFotografiaHttpMapper {

    private DescargarFotografiaHttpMapper() {
    }

    static ResponseEntity<byte[]> aResponse(DescargarFotografiaResult result) {
        return ArchivoHttp.descargar(
                result.nombreOriginal(),
                result.tipoContenido(),
                result.contenido());
    }
}
