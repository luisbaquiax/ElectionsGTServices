package com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.listarejecuciones.application.ListarEjecucionesUseCase;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.padronservice.modules.shared.application.api.pagination.SolicitudPagina;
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
class ListarEjecucionesEndpoint {

    private final ListarEjecucionesUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/empadronamiento/ejecuciones")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista las ejecuciones de la SAGA con sus pasos y compensaciones")
    Pagina<ListarEjecucionesResponse> listar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ListarEjecucionesRequest request,
            @Valid @ParameterObject SolicitudPagina pagina) {

        return useCase.ejecutar(ListarEjecucionesHttpMapper.aQuery(codigo, request, pagina))
                .convertir(ListarEjecucionesHttpMapper::aResponse);
    }
}
