package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application.ModificarEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.modificar.application.ModificarEleccionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class ModificarEleccionEndpoint {

    private final ModificarEleccionUseCase useCase;

    @PutMapping("/api/v1/elecciones/{codigo}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica el nombre y el calendario en CONFIGURACION")
    ModificarEleccionResponse modificar(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody ModificarEleccionRequest request) {
        ModificarEleccionResult result = useCase.ejecutar(
                ModificarEleccionHttpMapper.aCommand(codigo, request));
        return ModificarEleccionHttpMapper.aResponse(result);
    }
}
