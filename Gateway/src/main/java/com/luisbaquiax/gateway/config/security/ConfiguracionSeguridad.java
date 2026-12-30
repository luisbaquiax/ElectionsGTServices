package com.luisbaquiax.gateway.config.security;

import com.luisbaquiax.gateway.config.security.handlers.JsonAccessDeniedHandler;
import com.luisbaquiax.gateway.config.security.handlers.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Rechaza en la entrada las peticiones sin token válido. Los permisos por rol y recurso los
 * comprueba cada servicio.
 */
@Configuration
@EnableWebSecurity
class ConfiguracionSeguridad {

    private static final String[] RUTAS_DE_ESTADO = {
            "/actuator/health/**",
            "/actuator/info",
            "/{servicio}/actuator/health"
    };

    private static final String[] RUTAS_DE_ACCESO = {
            "/api/v1/auth/registro",
            "/api/v1/auth/login"
    };

    private static final String[] CONSULTAS_PUBLICAS = {
            "/api/v1/departamentos",
            "/api/v1/departamentos/{codigo}/municipios",
            "/api/v1/elecciones",
            "/api/v1/elecciones/{codigo}",
            "/api/v1/elecciones/{codigo}/partidos",
            "/api/v1/elecciones/{codigo}/candidaturas",
            "/api/v1/elecciones/{codigo}/participacion",
            "/api/v1/elecciones/{codigo}/resultados",
            "/api/v1/archivos/{id}"
    };

    @Bean
    SecurityFilterChain cadenaDeSeguridad(
            HttpSecurity http,
            JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(HttpMethod.GET, RUTAS_DE_ESTADO).permitAll()
                        .requestMatchers(HttpMethod.POST, RUTAS_DE_ACCESO).permitAll()
                        .requestMatchers(HttpMethod.GET, CONSULTAS_PUBLICAS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .oauth2ResourceServer(recurso -> recurso
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(Customizer.withDefaults()));
        return http.build();
    }
}
