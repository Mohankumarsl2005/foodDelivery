package com.fooddelivery.cart.dto;

import com.fooddelivery.cart.entity.Cart;
import com.fooddelivery.cart.entity.CartItem;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long restaurantId,
        List<CartItemView> items,
        int totalItems,
        BigDecimal total
) {

    public record CartItemView(
            Long foodItemId,
            String name,
            BigDecimal unitPrice,
            int quantity,
            BigDecimal subtotal
    ) {
        public static CartItemView from(CartItem item) {
            return new CartItemView(
                    item.getFoodItemId(),
                    item.getName(),
                    item.getUnitPrice(),
                    item.getQuantity(),
                    item.getSubtotal());
        }
    }

    public static CartResponse from(Cart cart) {
        return new CartResponse(
                cart.getRestaurantId(),
                cart.getItems().stream().map(CartItemView::from).toList(),
                cart.getTotalItems(),
                cart.getTotal());
    }
}
