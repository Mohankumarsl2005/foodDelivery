package com.fooddelivery.order.dto;

import java.math.BigDecimal;

public record OrderItemDetailResponse(
        Long id,
        Long orderId,
        Long foodItemId,
        String foodItemName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal subtotal
) {
}
