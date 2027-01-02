package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application.ModificarCentroResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.modificar.application.ModificarCentroUseCase;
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
@Tag(name = "Centros de votación")
class ModificarCentroEndpoint {

    private final ModificarCentroUseCase useCase;

    @PutMapping("/api/v1/elecciones/{codigo}/centros/{centro}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica un centro en CONFIGURACION")
    ModificarCentroResponse modificar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @Valid @RequestBody ModificarCentroRequest request) {
        ModificarCentroResult result = useCase.ejecutar(
                ModificarCentroHttpMapper.aCommand(codigo, centro, request));
        return ModificarCentroHttpMapper.aResponse(result);
    }
}
