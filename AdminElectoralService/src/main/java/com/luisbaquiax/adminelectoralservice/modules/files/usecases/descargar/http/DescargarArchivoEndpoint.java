package com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.http;

import com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.application.DescargarArchivoQuery;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.application.DescargarArchivoResult;
import com.luisbaquiax.adminelectoralservice.modules.files.usecases.descargar.application.DescargarArchivoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** El nombre original no se devuelve: puede contener datos personales. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Archivos")
class DescargarArchivoEndpoint {

    private final DescargarArchivoUseCase useCase;

    /** Spring Security agrega {@code X-Content-Type-Options: nosniff} a toda respuesta. */
    @GetMapping("/api/v1/archivos/{id}")
    @SecurityRequirements
    @Operation(summary = "Descarga una imagen pública")
    ResponseEntity<byte[]> descargar(@PathVariable("id") long id) {
        DescargarArchivoResult result = useCase.ejecutar(new DescargarArchivoQuery(id));
        return DescargarArchivoHttpMapper.aResponse(result);
    }
}
