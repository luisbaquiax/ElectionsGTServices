package com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listarmunicipios.http;

import com.luisbaquiax.adminelectoralservice.modules.renap.usecases.listarmunicipios.application.ListarMunicipiosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Territorios")
class ListarMunicipiosEndpoint {

    private final ListarMunicipiosUseCase listarMunicipios;

    @GetMapping("/api/v1/departamentos/{codigo}/municipios")
    @SecurityRequirements
    @Operation(summary = "Lista los municipios de un departamento")
    List<ListarMunicipiosResponse> listar(@PathVariable("codigo") String codigo) {
        return listarMunicipios.ejecutar(ListarMunicipiosHttpMapper.aQuery(codigo)).stream()
                .map(ListarMunicipiosHttpMapper::aResponse)
                .toList();
    }
}
