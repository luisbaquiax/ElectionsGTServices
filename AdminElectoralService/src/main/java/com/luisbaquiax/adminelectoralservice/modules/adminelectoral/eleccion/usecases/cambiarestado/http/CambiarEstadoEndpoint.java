package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.cambiarestado.application.CambiarEstadoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class CambiarEstadoEndpoint {

    private final CambiarEstadoUseCase useCase;

    @PostMapping("/api/v1/elecciones/{codigo}/transiciones")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Pasa la elección a PROGRAMADA, ABIERTA o CERRADA")
    CambiarEstadoResponse cambiar(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody CambiarEstadoRequest request) {
        CambiarEstadoResult result = useCase.ejecutar(
                CambiarEstadoHttpMapper.aCommand(codigo, request));
        return CambiarEstadoHttpMapper.aResponse(result);
    }
}
