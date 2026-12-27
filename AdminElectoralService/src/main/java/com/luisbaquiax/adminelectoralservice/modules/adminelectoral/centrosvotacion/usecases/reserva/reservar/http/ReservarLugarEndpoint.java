package com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.http;

import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application.ReservarLugarResult;
import com.luisbaquiax.adminelectoralservice.modules.adminelectoral.centrosvotacion.usecases.reserva.reservar.application.ReservarLugarUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Uso interno: solo lo llama otro servicio con su propia credencial. */
@RestController
@RequiredArgsConstructor
@Tag(name = "Reservas (interno)")
class ReservarLugarEndpoint {

    private final ReservarLugarUseCase useCase;

    /** PUT porque es idempotente: se puede repetir si la respuesta no llegó. */
    @PutMapping("/internal/reservas/{sagaId}")
    @PreAuthorize("hasRole('SERVICE')")
    @Operation(summary = "Reserva un lugar en una mesa del municipio")
    ReservarLugarResponse reservar(
            @PathVariable("sagaId") UUID sagaId,
            @Valid @RequestBody ReservarLugarRequest request) {
        ReservarLugarResult result = useCase.ejecutar(
                ReservarLugarHttpMapper.aCommand(sagaId, request));
        return ReservarLugarHttpMapper.aResponse(result);
    }
}
