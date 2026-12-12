package com.fooddelivery.cart.entity;

import java.math.BigDecimal;

/** A single line in a shopping cart (price snapshot at add time). */
public class CartItem {

    private Long foodItemId;

    private String name;

    private BigDecimal unitPrice;

    private int quantity;

    private Long restaurantId;

    public CartItem() {
    }

    public CartItem(Long foodItemId, String name, BigDecimal unitPrice, int quantity, Long restaurantId) {
        this.foodItemId = foodItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.restaurantId = restaurantId;
    }

    public BigDecimal getSubtotal() {
        return unitPrice == null ? BigDecimal.ZERO : unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getFoodItemId() { return foodItemId; }
    public void setFoodItemId(Long foodItemId) { this.foodItemId = foodItemId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
}
