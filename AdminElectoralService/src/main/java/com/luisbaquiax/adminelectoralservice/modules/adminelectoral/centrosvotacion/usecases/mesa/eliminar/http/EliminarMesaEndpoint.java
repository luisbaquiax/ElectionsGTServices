package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.eliminar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.eliminar.application.EliminarMesaCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.eliminar.application.EliminarMesaUseCase;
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
@Tag(name = "Mesas")
class EliminarMesaEndpoint {

    private final EliminarMesaUseCase useCase;

    @DeleteMapping("/api/v1/elecciones/{codigo}/centros/{centro}/mesas/{mesa}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Elimina una mesa en CONFIGURACION")
    void eliminar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @PathVariable("mesa") String mesa) {
        useCase.ejecutar(new EliminarMesaCommand(codigo, centro, mesa));
    }
}
