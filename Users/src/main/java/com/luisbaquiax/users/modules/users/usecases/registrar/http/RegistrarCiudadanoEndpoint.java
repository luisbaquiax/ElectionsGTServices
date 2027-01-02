package com.luisbaquiax.users.modules.users.usecases.registrar.http;

import com.luisbaquiax.users.modules.users.usecases.registrar.application.RegistrarCiudadanoResult;
import com.luisbaquiax.users.modules.users.usecases.registrar.application.RegistrarCiudadanoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Acceso")
class RegistrarCiudadanoEndpoint {

    private final RegistrarCiudadanoUseCase useCase;

    @PostMapping("/api/v1/auth/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Registra la cuenta de un ciudadano habilitado en RENAP")
    RegistrarCiudadanoResponse registrar(@Valid @RequestBody RegistrarCiudadanoRequest request) {
        RegistrarCiudadanoResult result =
                useCase.ejecutar(RegistrarCiudadanoHttpMapper.aCommand(request));
        return RegistrarCiudadanoHttpMapper.aResponse(result);
    }
}
