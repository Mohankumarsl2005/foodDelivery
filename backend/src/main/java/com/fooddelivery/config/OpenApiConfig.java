package com.fooddelivery.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.fooddelivery.common.response.ApiDocsController;

/**
 * OpenAPI metadata beans consumed by ApiDocsController, which serves
 * an OpenAPI 3 description of the API at /v3/api-docs without any
 * third-party dependency.
 *
 * To enable the full interactive Swagger UI instead, add
 * springdoc-openapi-starter-webmvc-ui (see README) and disable this
 * module via spring.autoconfigure... not needed - springdoc takes
 * over /v3/api-docs automatically.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiInfo openApiInfo() {
        return new OpenApiInfo(
                "FoodDelivery API",
                "REST API for the FoodDelivery platform: authentication, restaurants, "
                        + "menus, carts, orders, payments and notifications.",
                "v1",
                "FoodExpress Support",
                "support@foodexpress.com");
    }

    /** Simple record carrying the API metadata. */
    public record OpenApiInfo(
            String title,
            String description,
            String version,
            String contactName,
            String contactEmail
    ) {
    }
}
