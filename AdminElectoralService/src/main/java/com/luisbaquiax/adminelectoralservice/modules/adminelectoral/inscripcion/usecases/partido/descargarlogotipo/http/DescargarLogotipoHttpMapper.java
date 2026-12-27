package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.partido.descargarlogotipo.application.DescargarLogotipoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.inscripcion.usecases.solicitud.http.ArchivoHttp;
import org.springframework.http.ResponseEntity;

/** Traduce el resultado a una descarga HTTP. */
final class DescargarLogotipoHttpMapper {

    private DescargarLogotipoHttpMapper() {
    }

    static ResponseEntity<byte[]> aResponse(DescargarLogotipoResult result) {
        return ArchivoHttp.descargar(
                result.nombreOriginal(),
                result.tipoContenido(),
                result.contenido());
    }
}
