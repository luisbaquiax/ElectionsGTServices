package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application.EliminarCentroCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.eliminar.application.EliminarCentroUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Centros de votación")
class EliminarCentroEndpoint {

    private final EliminarCentroUseCase useCase;

    @DeleteMapping("/api/v1/elecciones/{codigo}/centros/{centro}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Elimina un centro y sus mesas en CONFIGURACION")
    void eliminar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro) {
        useCase.ejecutar(new EliminarCentroCommand(codigo, centro));
    }
}
