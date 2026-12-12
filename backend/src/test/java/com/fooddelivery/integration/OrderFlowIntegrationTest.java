package com.fooddelivery.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end customer journey: register -> login -> owner publishes a menu ->
 * customer fills the cart -> checkout -> payment -> order confirmed.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@AutoConfigureMockMvc
class OrderFlowIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String customerToken;
    private static String ownerToken;
    private static String adminToken;
    private static long restaurantId;
    private static long foodItemId;
    private static long orderId;
    private static long paymentId;

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    @Test
    @Order(1)
    void registerCustomerAndLogin() throws Exception {
        mockMvc.perform(post("/api/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Asha Rao","email":"asha@example.com",
                                 "password":"password123","phoneNumber":"+91 98765 43210"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("CUSTOMER"));

        customerToken = login("asha@example.com", "password123");
    }

    @Test
    @Order(2)
    void adminCreatesOwnerAndRestaurantMenu() throws Exception {
        adminToken = login("admin@example.com", "ChangeThisAdmin123!");

        mockMvc.perform(post("/api/users/restaurant-owner")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Vikram Shetty","email":"vikram@example.com",
                                 "password":"password123"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("RESTAURANT_OWNER"));

        ownerToken = login("vikram@example.com", "password123");

        MvcResult restaurant = mockMvc.perform(post("/api/restaurants")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Tandoor House","address":"12 MG Road, Bengaluru",
                                 "cuisineType":"North Indian","phoneNumber":"+91 98765 43210"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        restaurantId = objectMapper.readTree(restaurant.getResponse().getContentAsString())
                .get("id").asLong();

        MvcResult food = mockMvc.perform(post(
                                "/api/restaurants/" + restaurantId + "/food-items")
                        .header("Authorization", "Bearer " + ownerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Butter Chicken\",\"price\":350.00}"))
                .andExpect(status().isOk())
                .andReturn();
        foodItemId = objectMapper.readTree(food.getResponse().getContentAsString())
                .get("id").asLong();
    }

    @Test
    @Order(3)
    void cartCheckoutAndPayment() throws Exception {
        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"foodItemId\":" + foodItemId + ",\"quantity\":2}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(2));

        MvcResult checkout = mockMvc.perform(post("/api/cart/checkout")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode order = objectMapper.readTree(checkout.getResponse().getContentAsString());
        orderId = order.get("id").asLong();
        assertEquals(new BigDecimal("700.00"), order.get("totalAmount").decimalValue());

        // cart must be empty after checkout
        mockMvc.perform(get("/api/cart")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(0));

        MvcResult paymentResult = mockMvc.perform(post("/api/payments/order/" + orderId)
                        .queryParam("paymentMethod", "UPI")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isCreated())
                .andReturn();
        paymentId = objectMapper.readTree(paymentResult.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(post("/api/payments/" + paymentId + "/confirm")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));

        mockMvc.perform(get("/api/orders/" + orderId)
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @Order(4)
    void adminSeesStatsAndCustomerCannot() throws Exception {
        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orders").value(1));

        mockMvc.perform(get("/api/admin/stats")
                        .header("Authorization", "Bearer " + customerToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void kafkaConsumerWritesNotification() {
        // the order-created event flows: outbox -> Kafka -> notification table
        org.awaitility.Awaitility.await().alias("notification for the order")
                .atMost(Duration.ofSeconds(30))
                .pollInterval(Duration.ofSeconds(2))
                .untilAsserted(() -> mockMvc.perform(get("/api/notifications/me")
                                .header("Authorization", "Bearer " + customerToken))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[0].message")
                                .value(org.hamcrest.Matchers.containsString("has been placed"))));
    }

    private static void assertEquals(Object expected, Object actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected, actual);
    }
}
