package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.config;

import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.notificaciones.*}. Las explica {@link PoliticaEnvio}.
 *
 * @param intervalo pausa entre ciclos de envío
 */
@Validated
@ConfigurationProperties(prefix = "app.notificaciones")
record PropiedadesNotificaciones(
        @NotNull Duration intervalo,
        @Min(1) int lote,
        @NotNull Duration reserva,
        @Min(1) int maximoIntentos,
        @NotNull Duration esperaInicial,
        @NotNull Duration esperaMaxima) {
}
