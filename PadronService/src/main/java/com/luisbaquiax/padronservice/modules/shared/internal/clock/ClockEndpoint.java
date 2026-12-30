package com.luisbaquiax.padronservice.modules.shared.internal.clock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Reloj de este servicio; el de AdminElectoralService está en {@code /api/v1/clock}.
 * Solo existe con {@code app.reloj.configurable=true}; apagado, la ruta responde 404.
 */
@RestController
@RequestMapping("/api/v1/clock/padron")
@ConditionalOnBooleanProperty("app.reloj.configurable")
@PreAuthorize("hasRole('ADMINISTRADOR_ELECTORAL')")
@RequiredArgsConstructor
@Tag(name = "Reloj de pruebas")
class ClockEndpoint {

    private final ConfigurableClock reloj;

    @GetMapping
    @Operation(summary = "Consulta la hora de la aplicación y la hora real")
    ClockStatusResponse consultar() {
        return respuesta(reloj.estado());
    }

    @PutMapping
    @Operation(summary = "Simula una fecha y hora de Guatemala")
    ClockStatusResponse simular(@Valid @RequestBody SetClockRequest solicitud) {
        return respuesta(reloj.simular(solicitud.dateTime()));
    }

    @PostMapping("/reset")
    @Operation(summary = "Vuelve a la hora real")
    ClockStatusResponse restablecer() {
        return respuesta(reloj.restablecer());
    }

    private ClockStatusResponse respuesta(ConfigurableClock.Estado estado) {
        return ClockStatusResponse.desde(estado, reloj.getZone());
    }
}
