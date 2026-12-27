package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.candidatura.descargardocumento.application.DescargarDocumentoCandidaturaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import org.springframework.http.ResponseEntity;

/** Traduce el resultado a una descarga HTTP. */
final class DescargarDocumentoCandidaturaHttpMapper {

    private DescargarDocumentoCandidaturaHttpMapper() {
    }

    static ResponseEntity<byte[]> aResponse(DescargarDocumentoCandidaturaResult result) {
        return ArchivoHttp.descargar(
                result.nombreOriginal(),
                result.tipoContenido(),
                result.contenido());
    }
}
