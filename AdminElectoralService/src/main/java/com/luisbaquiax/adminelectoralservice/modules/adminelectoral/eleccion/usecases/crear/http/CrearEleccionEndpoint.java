package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.crear.application.CrearEleccionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class CrearEleccionEndpoint {

    private final CrearEleccionUseCase useCase;

    @PostMapping("/api/v1/elecciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Crea una elección en CONFIGURACION")
    CrearEleccionResponse crear(@Valid @RequestBody CrearEleccionRequest request) {
        CrearEleccionResult result = useCase.ejecutar(CrearEleccionHttpMapper.aCommand(request));
        return CrearEleccionHttpMapper.aResponse(result);
    }
}
