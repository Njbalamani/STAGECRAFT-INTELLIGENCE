package com.stagecraft.intelligence.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI stagecraftOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stagecraft Intelligence API")
                        .version("1.0.0")
                        .description("AI-powered live entertainment and stage production ecosystem. "
                                + "All lighting previews are simulations and are not validated photometric calculations. "
                                + "Venue models are layout visualizations, not certified safety simulations.")
                        .contact(new Contact().name("Stagecraft Intelligence").email("platform@stagecraft.io")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components().addSecuritySchemes("bearerAuth",
                        new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
