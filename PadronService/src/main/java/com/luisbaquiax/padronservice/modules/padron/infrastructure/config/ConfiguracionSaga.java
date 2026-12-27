package com.luisbaquiax.padronservice.modules.padron.infrastructure.config;

import com.luisbaquiax.padronservice.modules.padron.domain.services.PoliticaRecuperacion;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
@EnableConfigurationProperties(PropiedadesSaga.class)
class ConfiguracionSaga {

    @Bean
    PoliticaRecuperacion politicaRecuperacion(PropiedadesSaga propiedades) {
        return new PoliticaRecuperacion(
                propiedades.lote(),
                propiedades.margen(),
                propiedades.esperaInicial(),
                propiedades.esperaMaxima());
    }
}
