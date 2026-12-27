package com.luisbaquiax.gateway.config.clientes;

import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.springframework.boot.http.client.HttpComponentsClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.autoconfigure.ClientHttpRequestFactoryBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionClienteHttp {

    /**
     * Apache HttpClient repite por defecto cualquier petición que recibe un 503 o un 429, incluso
     * un POST. El Gateway no reintenta: decide cada servicio, que sabe si la operación es idempotente.
     */
    @Bean
    ClientHttpRequestFactoryBuilderCustomizer<HttpComponentsClientHttpRequestFactoryBuilder>
            sinReintentos() {

        return fabrica -> fabrica.withHttpClientCustomizer(
                HttpClientBuilder::disableAutomaticRetries);
    }
}
