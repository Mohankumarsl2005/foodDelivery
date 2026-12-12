package com.fooddelivery.order.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemAddRequest(
        @NotNull @Positive Long orderId,
        @NotNull @Positive Long foodItemId,
        @NotNull @Positive @Max(100) Integer quantity
) {
}
