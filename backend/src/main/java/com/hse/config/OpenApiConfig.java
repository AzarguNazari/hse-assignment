package com.hse.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI productStoreOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HSE Store API")
                        .version("1.0.0")
                        .description("REST API for the HSE Store product catalog."))
                .tags(List.of(
                        new Tag()
                                .name("Categories")
                                .description("Create, read, update and delete product categories, including the category tree."),
                        new Tag()
                                .name("Products")
                                .description("Browse, search and manage products in the catalog."),
                        new Tag()
                                .name("Exchange Rates")
                                .description("Fetch the latest exchange rates and convert amounts between currencies.")
                ));
    }
}
