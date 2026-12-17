package io.github.agusgonz.aeroreserve.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI aeroReserveOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AeroReserve Flight Management & Booking API")
                        .description("RESTful backend API for flight scheduling, fare tiers, airport networks, fleet management, and reservation processing.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("Agustin Gonzalez")
                                .url("https://github.com/agusgonz")));
    }
}
