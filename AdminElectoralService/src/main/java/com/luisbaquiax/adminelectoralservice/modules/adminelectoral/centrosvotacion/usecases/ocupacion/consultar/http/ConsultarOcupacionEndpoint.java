package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.ocupacion.consultar.application.ConsultarOcupacionUseCase;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Padrón")
class ConsultarOcupacionEndpoint {

    private final ConsultarOcupacionUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/ocupacion")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Ocupación por departamento, municipio, centro o mesa")
    Pagina<ConsultarOcupacionResponse> consultar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ConsultarOcupacionRequest request,
            @Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(ConsultarOcupacionHttpMapper.aQuery(codigo, request, pagina))
                .convertir(ConsultarOcupacionHttpMapper::aResponse);
    }
}
