package com.luisbaquiax.users.modules.shared.internal.config;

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
                        .title("ElectionsGT: Usuarios")
                        .version("v1")
                        .description("Inicie sesión en POST /api/v1/auth/login y use el token "
                                + "con el botón Authorize."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, esquema))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
