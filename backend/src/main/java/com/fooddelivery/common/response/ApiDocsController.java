package com.fooddelivery.common.response;

import com.fooddelivery.config.OpenApiConfig.OpenApiInfo;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.fooddelivery.config.OpenApiConfig;
import com.fooddelivery.order.entity.Order;
import com.fooddelivery.payment.entity.Payment;
import com.fooddelivery.restaurant.entity.Restaurant;
import com.fooddelivery.user.entity.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Serves a hand-maintained OpenAPI 3.0 document at /v3/api-docs.
 * Replaces the swagger UI dependency; any OpenAPI viewer can point
 * at this URL.
 */
@RestController
public class ApiDocsController {

    private final OpenApiInfo info;

    public ApiDocsController(OpenApiInfo info) {
        this.info = info;
    }

    @GetMapping(value = "/v3/api-docs", produces = "application/json")
    public Map<String, Object> openApi() {
        Map<String, Object> doc = new LinkedHashMap<>();
        doc.put("openapi", "3.0.3");
        doc.put("info", Map.of(
                "title", info.title(),
                "description", info.description(),
                "version", info.version(),
                "contact", Map.of("name", info.contactName(), "email", info.contactEmail())));
        doc.put("servers", List.of(Map.of("url", "/", "description", "current host")));
        doc.put("components", Map.of(
                "securitySchemes", Map.of(
                        "bearerAuth", Map.of(
                                "type", "http",
                                "scheme", "bearer",
                                "bearerFormat", "JWT"))));
        doc.put("paths", paths());
        return doc;
    }

    private Map<String, Object> paths() {
        Map<String, Object> paths = new LinkedHashMap<>();

        // auth
        paths.put("/api/auth/login", op("post", "Login and receive a JWT access token", false));
        paths.put("/api/users/register", op("post", "Register a CUSTOMER account", false));
        paths.put("/api/users/me", op("get", "Current authenticated user profile", true));
        paths.put("/api/users/{id}", op("get", "User profile by id", true));
        paths.put("/api/users/email", op("get", "User profile by email query parameter", true));
        paths.put("/api/users/restaurant-owner", op("post", "Create a RESTAURANT_OWNER account", true));

        // restaurants & menus
        paths.put("/api/restaurants", op("get", "List restaurants (public)", false));
        paths.put("/api/restaurants", op("post", "Create a restaurant (owner/admin)", true));
        paths.put("/api/restaurants/{id}", op("get", "Restaurant by id (public)", false));
        paths.put("/api/restaurants/{id}", op("put", "Update a restaurant (owner/admin)", true));
        paths.put("/api/restaurants/{id}", op("delete", "Delete a restaurant (owner/admin)", true));
        paths.put("/api/restaurants/{restaurantId}/food-items", op("get", "Menu of a restaurant (public)", false));
        paths.put("/api/restaurants/{restaurantId}/food-items", op("post", "Add a food item (owner/admin)", true));
        paths.put("/api/restaurants/{restaurantId}/food-items/{foodItemId}", op("put", "Update a food item", true));
        paths.put("/api/restaurants/{restaurantId}/food-items/{foodItemId}", op("delete", "Delete a food item", true));
        paths.put("/api/restaurants/{restaurantId}/food-items/{foodItemId}/image", op("post", "Upload a food item image", true));

        // cart
        paths.put("/api/cart", op("get", "Current customer's cart", true));
        paths.put("/api/cart", op("delete", "Clear the cart", true));
        paths.put("/api/cart/items", op("post", "Add an item to the cart", true));
        paths.put("/api/cart/items/{foodItemId}", op("put", "Update quantity (0 removes)", true));
        paths.put("/api/cart/items/{foodItemId}", op("delete", "Remove an item", true));
        paths.put("/api/cart/checkout", op("post", "Place an order from the cart", true));

        // orders
        paths.put("/api/orders", op("get", "Orders of the authenticated customer", true));
        paths.put("/api/orders", op("post", "Create an order directly", true));
        paths.put("/api/orders/{id}", op("get", "Order by id (owner only)", true));
        paths.put("/api/order-items", op("get", "Order items of the authenticated user", true));
        paths.put("/api/order-items", op("post", "Add an item to a placed order", true));
        paths.put("/api/order-items/{id}", op("get", "Order item by id", true));
        paths.put("/api/order-items/{id}", op("delete", "Remove an item from a placed order", true));

        // payments
        paths.put("/api/payments/order/{orderId}", op("post", "Create a payment for an order", true));
        paths.put("/api/payments/{paymentId}", op("get", "Payment by id", true));
        paths.put("/api/payments/{paymentId}/confirm", op("post", "Process a pending payment via the gateway", true));
        paths.put("/api/payments/order/{orderId}", op("get", "Payment of an order", true));

        // notifications
        paths.put("/api/notifications/me", op("get", "Notifications of the authenticated user", true));
        paths.put("/api/notifications/{id}/read", op("patch", "Mark a notification as read", true));

        // admin
        paths.put("/api/admin/stats", op("get", "Platform statistics (admin)", true));
        paths.put("/api/admin/users", op("get", "All users (admin)", true));
        paths.put("/api/admin/users/{id}/enabled", op("patch", "Enable/disable a user (admin)", true));
        paths.put("/api/admin/orders", op("get", "All orders (admin)", true));

        return paths;
    }

    private Map<String, Object> op(String method, String summary, boolean secured) {
        Map<String, Object> operation = new LinkedHashMap<>();
        operation.put("summary", summary);
        if (secured) {
            operation.put("security", List.of(Map.of("bearerAuth", List.of())));
        }
        return Map.of(method, operation);
    }
}
