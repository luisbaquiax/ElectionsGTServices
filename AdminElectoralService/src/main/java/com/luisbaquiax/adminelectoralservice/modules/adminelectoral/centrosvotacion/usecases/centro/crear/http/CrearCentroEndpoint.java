package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.crear.application.CrearCentroUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Centros de votación")
class CrearCentroEndpoint {

    private final CrearCentroUseCase useCase;

    @PostMapping("/api/v1/elecciones/{codigo}/centros")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Crea un centro en CONFIGURACION")
    CrearCentroResponse crear(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody CrearCentroRequest request) {
        CrearCentroResult result = useCase.ejecutar(
                CrearCentroHttpMapper.aCommand(codigo, request));
        return CrearCentroHttpMapper.aResponse(result);
    }
}
