package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargardocumento.application.DescargarDocumentoPartidoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import org.springframework.http.ResponseEntity;

/** Traduce el resultado a una descarga HTTP. */
final class DescargarDocumentoPartidoHttpMapper {

    private DescargarDocumentoPartidoHttpMapper() {
    }

    static ResponseEntity<byte[]> aResponse(DescargarDocumentoPartidoResult result) {
        return ArchivoHttp.descargar(
                result.nombreOriginal(),
                result.tipoContenido(),
                result.contenido());
    }
}
