package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application.ConsultarEleccionQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application.ConsultarEleccionResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.consultar.application.ConsultarEleccionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class ConsultarEleccionEndpoint {

    private final ConsultarEleccionUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}")
    @SecurityRequirements
    @Operation(summary = "Consulta una elección y su calendario")
    ConsultarEleccionResponse consultar(@PathVariable("codigo") String codigo) {
        ConsultarEleccionResult result = useCase.ejecutar(new ConsultarEleccionQuery(codigo));
        return ConsultarEleccionHttpMapper.aResponse(result);
    }
}
