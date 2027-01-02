package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application.CrearMesaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.crear.application.CrearMesaUseCase;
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
@Tag(name = "Mesas")
class CrearMesaEndpoint {

    private final CrearMesaUseCase useCase;

    @PostMapping("/api/v1/elecciones/{codigo}/centros/{centro}/mesas")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Crea una mesa en CONFIGURACION")
    CrearMesaResponse crear(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @Valid @RequestBody CrearMesaRequest request) {
        CrearMesaResult result = useCase.ejecutar(
                CrearMesaHttpMapper.aCommand(codigo, centro, request));
        return CrearMesaHttpMapper.aResponse(result);
    }
}
