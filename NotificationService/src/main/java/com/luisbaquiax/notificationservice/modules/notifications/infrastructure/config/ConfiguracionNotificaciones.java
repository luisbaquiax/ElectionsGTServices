package com.luisbaquiax.notificationservice.modules.notifications.infrastructure.config;

import com.luisbaquiax.notificationservice.modules.notifications.domain.services.PoliticaEnvio;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(PropiedadesNotificaciones.class)
class ConfiguracionNotificaciones {

    @Bean
    PoliticaEnvio politicaEnvio(PropiedadesNotificaciones propiedades) {
        return new PoliticaEnvio(
                propiedades.lote(),
                propiedades.reserva(),
                propiedades.maximoIntentos(),
                propiedades.esperaInicial(),
                propiedades.esperaMaxima());
    }
}
