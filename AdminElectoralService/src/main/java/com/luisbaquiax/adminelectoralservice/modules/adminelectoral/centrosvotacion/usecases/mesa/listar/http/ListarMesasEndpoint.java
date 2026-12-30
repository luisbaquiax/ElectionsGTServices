package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application.ListarMesasQuery;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.mesa.listar.application.ListarMesasUseCase;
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
@Tag(name = "Mesas")
class ListarMesasEndpoint {

    private final ListarMesasUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/centros/{centro}/mesas")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista las mesas de un centro con sus lugares disponibles")
    Pagina<ListarMesasResponse> listar(
            @PathVariable("codigo") String codigo,
            @PathVariable("centro") String centro,
            @Valid @ParameterObject SolicitudPagina pagina) {
        return useCase.ejecutar(new ListarMesasQuery(codigo, centro, pagina))
                .convertir(ListarMesasHttpMapper::aResponse);
    }
}
