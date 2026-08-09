package com.project.ecommerce.configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.awt.*;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Bearer Token");

        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("Bearer Authentication");

        return new OpenAPI()
                .info(new Info()
                        .title("Ecommerce Backend")
                        .version("1.0")
                        .description("Ecommerce Backend")
                        .license(new License().name("Apache 2.0").url("http://url.com"))
                        .contact(new Contact().name("Akshat Garg").email("akshatgarg492@gmail.com")
                                .url("https://github.com/starheep")))
                .externalDocs(new ExternalDocumentation()
                        .description("Project Description")
                        .url("https://github.com/starheep"))
                .components(new Components()
                .addSecuritySchemes("Bearer Authentication", bearerScheme))
                .addSecurityItem(securityRequirement);
    }
}
