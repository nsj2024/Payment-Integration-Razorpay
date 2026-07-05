package com.payment.paymentIntegration.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Payment Integration API")
                        .version("1.0.0")
                        .description("REST API for managing orders and payments using Razorpay integration")
                        .contact(new Contact()
                                .name("Payment Team")
                                .email("support@example.com")
                                .url("https://example.com")))
                .addServersItem(new Server()
                        .url("http://localhost:8087")
                        .description("Development Server"));
    }
}

