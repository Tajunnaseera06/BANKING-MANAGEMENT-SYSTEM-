package com.banking.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for springdoc-openapi / Swagger documentation.
 * Enables JWT Bearer authentication globally inside the Swagger UI, allowing
 * administrators, employees, and customers to test protected endpoints.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bankingOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banking Management System API")
                        .description("### REST API documentation for the Banking Management System.\n\n" +
                                "To access secured endpoints, follow these steps:\n" +
                                "1. Authenticate via `/api/auth/login` to obtain a JWT access token.\n" +
                                "2. Click on the **Authorize** button in this UI.\n" +
                                "3. Paste the token into the Value text box (without any prefix like Bearer, the UI adds it automatically).\n" +
                                "4. Click **Authorize** to apply the token globally to your requests.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Banking Application Support")
                                .email("support@banking.com")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .name("bearerAuth")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Input your JWT Bearer token here. Format: [token-only]")));
    }
}
