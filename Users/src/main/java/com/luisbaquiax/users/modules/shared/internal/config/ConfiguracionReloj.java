package com.luisbaquiax.users.modules.shared.internal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/** Reloj inyectable: las pruebas fijan la hora sin depender de {@code now()}. */
@Configuration
class ConfiguracionReloj {

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("America/Guatemala"));
    }
}
