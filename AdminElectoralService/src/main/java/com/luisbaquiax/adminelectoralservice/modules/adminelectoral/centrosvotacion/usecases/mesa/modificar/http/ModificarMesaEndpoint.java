package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application.ModificarMesaResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.modificar.application.ModificarMesaUseCase;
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
@Tag(name = "Mesas")
class ModificarMesaEndpoint {

    private final ModificarMesaUseCase useCase;

    @PutMapping("/api/v1/elecciones/{codigo}/centros/{centro}/mesas/{mesa}")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Modifica la capacidad de una mesa en CONFIGURACION")
    ModificarMesaResponse modificar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @PathVariable("mesa") String mesa,
            @Valid @RequestBody ModificarMesaRequest request) {
        ModificarMesaResult result = useCase.ejecutar(
                ModificarMesaHttpMapper.aCommand(codigo, centro, mesa, request));
        return ModificarMesaHttpMapper.aResponse(result);
    }
}
