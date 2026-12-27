package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.liberar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.liberar.application.LiberarLugarCommand;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.liberar.application.LiberarLugarUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Uso interno: solo lo llama otro servicio con su propia credencial. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Reservas (interno)")
class LiberarLugarEndpoint {

    private final LiberarLugarUseCase useCase;

    @DeleteMapping("/internal/reservas/{sagaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SERVICE')")
    @Operation(summary = "Libera el lugar; responde igual aunque se repita")
    void liberar(@PathVariable("sagaId") UUID sagaId) {
        useCase.ejecutar(new LiberarLugarCommand(sagaId));
    }
}
