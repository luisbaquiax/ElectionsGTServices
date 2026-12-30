package com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listardepartamentos.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listardepartamentos.application.ListarDepartamentosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Territorios")
class ListarDepartamentosEndpoint {

    private final ListarDepartamentosUseCase listarDepartamentos;

    @GetMapping("/api/v1/departamentos")
    @SecurityRequirements
    @Operation(summary = "Lista los departamentos del catálogo de RENAP")
    List<ListarDepartamentosResponse> listar() {
        return listarDepartamentos.ejecutar().stream()
                .map(ListarDepartamentosHttpMapper::aResponse)
                .toList();
    }
}
