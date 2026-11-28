package com.turbopanda.kanban.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI kanbanOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Mini Kanban API")
                .description("API REST de um quadro Kanban com Spring Boot, JPA, Flyway e PostgreSQL")
                .version("1.0.0"));
    }
}
