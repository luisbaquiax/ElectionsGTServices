package com.luisbaquiax.padronservice.modules.shared.internal.config.clientes;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * Propiedades {@code app.clientes.*} de las llamadas a otros servicios.
 *
 * @param tiempoConexion  máximo para conectar
 * @param tiempoRespuesta máximo para recibir la respuesta
 * @param vigenciaToken   vigencia del token de servicio
 */
@Validated
@ConfigurationProperties(prefix = "app.clientes")
public record PropiedadesClientes(
        @NotNull Duration tiempoConexion,
        @NotNull Duration tiempoRespuesta,
        @NotNull Duration vigenciaToken) {
}
