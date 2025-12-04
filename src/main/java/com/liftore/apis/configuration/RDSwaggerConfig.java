package com.liftore.apis.configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

@OpenAPIDefinition(servers = {@Server(url = "/")})

@Configuration
public class RDSwaggerConfig {

    @Bean
    public OpenAPI springShopOpenAPI() {
        // Define security schemes
        Components components = new Components()
                .addSecuritySchemes("Token", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT") // JWT bearer format
                        .name("Authorization")
                        .description("JWT token is required for authenticated endpoints")
                        .in(SecurityScheme.In.HEADER))
                .addSecuritySchemes("APIKey", new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .scheme("apiKey")
                        .name("api-key")
                        .in(SecurityScheme.In.HEADER))
                .addSecuritySchemes("Partner", new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .name("Partner")
                        .in(SecurityScheme.In.HEADER));

        // Define security requirements
        SecurityRequirement apiKeyRequirement = new SecurityRequirement().addList("APIKey");
        SecurityRequirement tokenRequirement = new SecurityRequirement().addList("Token");
        SecurityRequirement partnerRequirement = new SecurityRequirement().addList("Partner");

        return new OpenAPI()
                .components(components)
                .security(Arrays.asList(apiKeyRequirement, tokenRequirement, partnerRequirement)) // Apply both security schemes
                .info(new Info().title("Liftore - New Gen D Commerce")
                        .description("Liftore is your ultimate e-commerce destination, where buying, selling, and even opening your own store is made effortless. Discover a wide range of pre-selected products curated for quality and variety, all within a user-friendly platform designed to empower entrepreneurs and shoppers alike. Join Liftore today and explore the convenience of e-commerce at your fingertips.")
                        .version("v0.0.1")
                        .license(new License().name("Liftore").url("https://shopperce.ai"))
                );
    }

}
