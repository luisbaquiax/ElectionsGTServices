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
            "/api/auth/registro",
            "/api/auth/login"
    };

    private static final String[] CONSULTAS_PUBLICAS = {
            "/api/departamentos",
            "/api/departamentos/{codigo}/municipios",
            "/api/elecciones",
            "/api/elecciones/{codigo}",
            "/api/elecciones/{codigo}/partidos",
            "/api/elecciones/{codigo}/candidaturas",
            "/api/elecciones/{codigo}/participacion",
            "/api/elecciones/{codigo}/resultados",
            "/api/archivos/{id}"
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
