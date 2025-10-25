package com.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Value("${server.port:8081}")
    private String serverPort;

    @Bean
    public OpenAPI userServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("☁\uFE0F User-Service API")
                        .description("""
                    ### Основные возможности:
                    - ✔️ **Управление пользователями** - полный CRUD функционал
                    - ✔️ **Обработка ошибок** - глобальная обработка исключений
                    """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Development Team")
                                .email("qwerty@example.com")
                                .url("https://github.com/LightningKot/LearningSpring"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://www.apache.org/licenses/LICENSE-2.0")));
    }

    @Bean
    public GroupedOpenApi userManagementApi() {
        return GroupedOpenApi.builder()
                .group("user-management")
                .pathsToMatch("/qwe_api/manage_users/**")
                .displayName("User Management API")
                .build();
    }

}