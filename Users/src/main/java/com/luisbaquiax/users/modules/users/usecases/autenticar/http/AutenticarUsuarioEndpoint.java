package com.luisbaquiax.users.modules.users.usecases.autenticar.http;

import com.luisbaquiax.users.modules.users.usecases.autenticar.application.AutenticarUsuarioResult;
import com.luisbaquiax.users.modules.users.usecases.autenticar.application.AutenticarUsuarioUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Acceso")
class AutenticarUsuarioEndpoint {

    private final AutenticarUsuarioUseCase useCase;

    @PostMapping("/api/v1/auth/login")
    @SecurityRequirements
    @Operation(summary = "Inicia sesión y devuelve un token Bearer")
    AutenticarUsuarioResponse autenticar(@Valid @RequestBody AutenticarUsuarioRequest request) {
        AutenticarUsuarioResult result =
                useCase.ejecutar(AutenticarUsuarioHttpMapper.aCommand(request));
        return AutenticarUsuarioHttpMapper.aResponse(result);
    }
}
