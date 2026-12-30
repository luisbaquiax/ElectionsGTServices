package com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.http;

import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoCommand;
import com.luisbaquiax.votingservice.modules.voting.usecases.emitirvoto.application.EmitirVotoUseCase;
import com.luisbaquiax.votingservice.modules.voting.usecases.helpers.http.CiudadanoHttp;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Votación")
class EmitirVotoEndpoint {

    private final EmitirVotoUseCase emitirVoto;

    @PostMapping("/api/v1/elecciones/{codigo}/votos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CIUDADANO')")
    @Operation(summary = "Emite la papeleta del ciudadano autenticado, una sola vez")
    EmitirVotoResponse votar(
            @PathVariable("codigo") String codigo,
            @RequestBody EmitirVotoRequest request,
            @Parameter(hidden = true) JwtAuthenticationToken autenticacion) {

        EmitirVotoCommand command = EmitirVotoHttpMapper.aCommand(
                codigo,
                CiudadanoHttp.desde(autenticacion),
                request);
        return EmitirVotoHttpMapper.aResponse(emitirVoto.ejecutar(command));
    }
}
