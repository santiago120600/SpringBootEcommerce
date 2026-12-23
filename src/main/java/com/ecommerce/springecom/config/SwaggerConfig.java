package com.ecommerce.springecom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class SwaggerConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                SecurityScheme bearerScheme = new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT Bearer Token");

                SecurityRequirement bearerRequirement = new SecurityRequirement()
                                .addList("Bearer Authentication");

                return new OpenAPI()
                                .info(new Info().title("Springecom API").version("1.0.0")
                                                .description("REST API for an e-commerce platform, with product and category management, "
                                                                + "user authentication, and shopping cart operations. Authentication uses "
                                                                + "JWT-based cookies.")
                                                .contact(new Contact().name("Santiago Castanon")
                                                                .email("santiagodev12@gmail.com")
                                                                .url("https://github.com/santiago120600/SpringBootEcommerce")))
                                .externalDocs(new ExternalDocumentation()
                                                .description("Project source code and documentation")
                                                .url("https://github.com/santiago120600/SpringBootEcommerce"))
                                .components(new Components().addSecuritySchemes("Bearer Authentication", bearerScheme))
                                .addSecurityItem(bearerRequirement);
        }
}
