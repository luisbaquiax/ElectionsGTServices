package com.luisbaquiax.votingservice.modules.shared.internal.config;

import com.luisbaquiax.votingservice.modules.shared.HoraGuatemala;
import com.luisbaquiax.votingservice.modules.shared.internal.clock.ConfigurableClock;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** Único reloj inyectable. Es el del sistema, salvo que se active el simulable. */
@Configuration
class ConfiguracionReloj {

    @Bean("reloj")
    @ConditionalOnBooleanProperty(
            name = "app.reloj.configurable",
            havingValue = false,
            matchIfMissing = true)
    Clock relojDelSistema() {
        return Clock.system(HoraGuatemala.ZONA);
    }

    @Bean("reloj")
    @ConditionalOnBooleanProperty("app.reloj.configurable")
    ConfigurableClock relojConfigurable() {
        return new ConfigurableClock(Clock.system(HoraGuatemala.ZONA));
    }
}
