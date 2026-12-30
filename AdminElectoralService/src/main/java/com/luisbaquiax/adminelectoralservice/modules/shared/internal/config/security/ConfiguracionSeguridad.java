package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.security;

import com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.security.handlers.JsonAccessDeniedHandler;
import com.luisbaquiax.adminelectoralservice.modules.shared.internal.config.security.handlers.JsonAuthenticationEntryPoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

/**
 * El servicio valida cada petición por sí mismo, porque puede llegar sin pasar por el Gateway.
 * Sin CORS: lo resuelve el Gateway.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
class ConfiguracionSeguridad {

    private static final String[] RUTAS_DE_INFRAESTRUCTURA = {
            "/actuator/health/**",
            "/actuator/info",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html"
    };

    private static final String[] ROLES_DE_USUARIO = {
            "CIUDADANO",
            "ADMINISTRADOR_ELECTORAL",
            "REVISOR_ELECTORAL"
    };

    private static final String[] CONSULTAS_PUBLICAS = {
            "/api/v1/departamentos",
            "/api/v1/departamentos/{codigo}/municipios",
            "/api/v1/elecciones",
            "/api/v1/elecciones/{codigo}",
            "/api/v1/elecciones/{codigo}/partidos",
            "/api/v1/elecciones/{codigo}/candidaturas",
            "/api/v1/archivos/{id}"
    };

    @Bean
    SecurityFilterChain cadenaDeSeguridad(
            HttpSecurity http,
            JwtAuthenticationConverter convertidorDeRoles,
            JsonAuthenticationEntryPoint entryPoint,
            JsonAccessDeniedHandler accessDeniedHandler) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion -> sesion
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(autorizacion -> autorizacion
                        .requestMatchers(RUTAS_DE_INFRAESTRUCTURA).permitAll()
                        .requestMatchers("/internal/**").hasRole(ValidadorEmisor.ROL_SERVICIO)
                        .requestMatchers(HttpMethod.GET, CONSULTAS_PUBLICAS).permitAll()
                        // Una credencial de servicio no sirve en las rutas de usuario.
                        .anyRequest().hasAnyRole(ROLES_DE_USUARIO))
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .oauth2ResourceServer(recurso -> recurso
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(convertidorDeRoles)));
        return http.build();
    }
}
