package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.web;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
class ConfiguracionFiltros {

    /** El filtro no se declara como bean: Modulith Observability lo envolvería en un proxy. */
    @Bean
    FilterRegistrationBean<FiltroTraza> registroFiltroTraza() {
        FilterRegistrationBean<FiltroTraza> registro =
                new FilterRegistrationBean<>(new FiltroTraza());
        registro.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registro;
    }
}
