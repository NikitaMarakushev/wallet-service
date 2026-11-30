package com.example.wallet.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI walletOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Wallet Service API")
                .version("v1")
                .description("P2P transfers with double-entry ledger, ordered pessimistic locking and idempotency"));
    }
}
