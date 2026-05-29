package com.power.sign.config;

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
    public OpenAPI signOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SIGN Service API")
                        .description("API de geração e fluxo de assinatura digital de contratos — Power Proposal Platform")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Power Engineering")
                                .email("engineering@power.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8081/api").description("Local"),
                        new Server().url("http://sign-service:8081/api").description("Docker")
                ));
    }
}
