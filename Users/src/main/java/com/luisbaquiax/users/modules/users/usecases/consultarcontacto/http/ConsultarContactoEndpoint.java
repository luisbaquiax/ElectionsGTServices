package com.luisbaquiax.users.modules.users.usecases.consultarcontacto.http;

import com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application.ConsultarContactoResult;
import com.luisbaquiax.users.modules.users.usecases.consultarcontacto.application.ConsultarContactoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Uso interno: solo lo llama otro servicio con su propia credencial. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Cuentas (interno)")
class ConsultarContactoEndpoint {

    private final ConsultarContactoUseCase useCase;

    /** POST aunque solo consulta: en la URL, el CUI quedaría en los logs de acceso. */
    @PostMapping("/internal/cuentas/contacto")
    @PreAuthorize("hasRole('SERVICE')")
    @Operation(summary = "Correo de la cuenta de un ciudadano")
    ConsultarContactoResponse consultar(@Valid @RequestBody ConsultarContactoRequest request) {
        ConsultarContactoResult result =
                useCase.ejecutar(ConsultarContactoHttpMapper.aQuery(request));
        return ConsultarContactoHttpMapper.aResponse(result);
    }
}
