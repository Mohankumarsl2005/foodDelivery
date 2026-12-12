package com.fooddelivery.cart.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** quantity = 0 removes the item from the cart. */
public record CartItemUpdateRequest(
        @NotNull
        @Min(0)
        @Max(100)
        Integer quantity
) {
}
