package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application.ListarCentrosQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.centro.listar.application.ListarCentrosUseCase;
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
@Tag(name = "Centros de votación")
class ListarCentrosEndpoint {

    private final ListarCentrosUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/centros")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista los centros con su capacidad y ocupación")
    Pagina<ListarCentrosResponse> listar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(new ListarCentrosQuery(codigo, pagina))
                .convertir(ListarCentrosHttpMapper::aResponse);
    }
}
