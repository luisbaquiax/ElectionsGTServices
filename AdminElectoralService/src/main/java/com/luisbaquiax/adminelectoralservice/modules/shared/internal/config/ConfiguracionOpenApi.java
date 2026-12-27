package com.luisbaquiax.adminelectoralservice.modules.shared.internal.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ConfiguracionOpenApi {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    OpenAPI documentacionOpenApi() {
        SecurityScheme esquema = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT");
        return new OpenAPI()
                .info(new Info()
                        .title("ElectionsGT: Administración electoral")
                        .version("v1")
                        .description("Las rutas /internal/** solo aceptan credenciales de servicio."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, esquema))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
