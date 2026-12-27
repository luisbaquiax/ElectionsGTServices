package com.luisbaquiax.notificationservice.modules.shared.internal.config;

import com.luisbaquiax.notificationservice.modules.shared.HoraGuatemala;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Siempre la hora real: este servicio no tiene reloj simulable, porque los reintentos de los correos
 * dependen del tiempo transcurrido y no de las fechas de la elección.
 */
@Configuration
class ConfiguracionReloj {

    @Bean
    Clock reloj() {
        return Clock.system(HoraGuatemala.ZONA);
    }
}
