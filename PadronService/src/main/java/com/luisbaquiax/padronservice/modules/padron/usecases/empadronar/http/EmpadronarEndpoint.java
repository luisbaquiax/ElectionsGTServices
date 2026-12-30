package com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.http;

import com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application.EmpadronarCommand;
import com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application.EmpadronarResult;
import com.luisbaquiax.padronservice.modules.padron.usecases.empadronar.application.EmpadronarUseCase;
import com.luisbaquiax.padronservice.modules.padron.usecases.helpers.CiudadanoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Padrón")
class EmpadronarEndpoint {

    private final EmpadronarUseCase useCase;

    @PostMapping("/api/v1/elecciones/{codigo}/empadronamiento")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Empadrona al ciudadano autenticado y le asigna una mesa")
    EmpadronarResponse empadronar(
            @PathVariable("codigo") String codigo,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        EmpadronarResult result = useCase.ejecutar(new EmpadronarCommand(
                codigo,
                CiudadanoHttp.desde(autenticacion)));
        return EmpadronarHttpMapper.aResponse(result);
    }
}
