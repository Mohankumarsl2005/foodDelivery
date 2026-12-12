package com.fooddelivery.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

/** The application context must boot against real infrastructure. */
class FoodDeliveryApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
        assertDoesNotThrow(() -> { });
    }
}
