package com.fooddelivery.common.exception;

import com.fooddelivery.restaurant.entity.Restaurant;

public class RestaurantNotFoundException extends NotFoundException {

    public RestaurantNotFoundException(Long id) {
        super("Restaurant not found with id: " + id);
    }
}
