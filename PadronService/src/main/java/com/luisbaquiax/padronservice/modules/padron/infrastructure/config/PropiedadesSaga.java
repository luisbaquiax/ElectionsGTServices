package com.luisbaquiax.padronservice.modules.padron.infrastructure.config;

import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.saga.*}. Las explica {@link PoliticaRecuperacion}.
 *
 * @param intervalo pausa entre ciclos de recuperación
 */
@Validated
@ConfigurationProperties(prefix = "app.saga")
record PropiedadesSaga(
        @NotNull Duration intervalo,
        @Min(1) int lote,
        @NotNull Duration margen,
        @NotNull Duration esperaInicial,
        @NotNull Duration esperaMaxima) {
}
