package com.luisbaquiax.padronservice.modules.padron.usecases.listar.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.listar.application.ListarPadronUseCase;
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
class ListarPadronEndpoint {

    private final ListarPadronUseCase useCase;

    @GetMapping("/api/v1/elecciones/{codigo}/padron")
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Lista a los ciudadanos empadronados con su mesa")
    Pagina<ListarPadronResponse> listar(
            @PathVariable("codigo") String codigo,
            @Valid @ParameterObject ListarPadronRequest request,
            @Valid @ParameterObject SolicitudPagina pagina) {

        return useCase.ejecutar(ListarPadronHttpMapper.aQuery(codigo, request, pagina))
                .convertir(ListarPadronHttpMapper::aResponse);
    }
}
