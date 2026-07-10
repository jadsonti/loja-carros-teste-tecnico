package com.jadson.lojacarros.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Loja de Carros API")
                        .description("API do teste técnico — gestão de estoque, reserva e venda de veículos")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jadson José Oliveira Silva")
                                .email("jadsonjose.desenvolvedor@gmail.com")));
    }
}
