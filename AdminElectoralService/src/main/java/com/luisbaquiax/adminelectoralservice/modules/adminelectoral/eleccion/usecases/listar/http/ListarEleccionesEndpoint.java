package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.application.ListarEleccionesQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.eleccion.usecases.listar.application.ListarEleccionesUseCase;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.Pagina;
import com.luisbaquiax.adminelectoralservice.modules.shared.application.api.pagination.SolicitudPagina;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Elecciones")
class ListarEleccionesEndpoint {

    private final ListarEleccionesUseCase useCase;

    @GetMapping("/api/v1/elecciones")
    @SecurityRequirements
    @Operation(summary = "Lista las elecciones, de la más reciente a la más antigua")
    Pagina<ListarEleccionesResponse> listar(@Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(new ListarEleccionesQuery(pagina))
                .convertir(ListarEleccionesHttpMapper::aResponse);
    }
}
