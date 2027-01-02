package com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.http;

import com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application.PublicarResultadosCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.publicarresultados.application.PublicarResultadosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Resultados")
class PublicarResultadosEndpoint {

    private final PublicarResultadosUseCase publicarResultados;

    @PostMapping("/api/v1/elecciones/{codigo}/resultados/publicaciones")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
    @Operation(summary = "Publica los resultados preliminares y después los definitivos")
    PublicarResultadosResponse publicar(
            @PathVariable("codigo") String codigo,
            @Valid @RequestBody PublicarResultadosRequest request) {

        PublicarResultadosCommand command = PublicarResultadosHttpMapper.aCommand(codigo, request);
        return PublicarResultadosHttpMapper.aResponse(publicarResultados.ejecutar(command));
    }
}
