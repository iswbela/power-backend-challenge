package com.power.crm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crmOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CRM Service API")
                        .description("API de gerenciamento de propostas comerciais — Power Proposal Platform")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Power Engineering")
                                .email("engineering@power.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080/api").description("Local"),
                        new Server().url("http://crm-service:8080/api").description("Docker")
                ));
    }
}
