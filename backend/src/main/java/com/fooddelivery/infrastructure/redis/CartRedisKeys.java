package com.fooddelivery.infrastructure.redis;

/** Central definition of Redis key names and TTLs. */
public final class CartRedisKeys {

    /** All cart keys live under this namespace. */
    public static final String CART_PREFIX = "fooddelivery:cart:";

    private CartRedisKeys() {
    }

    /** Redis key of the cart for the given customer email. */
    public static String forEmail(String email) {
        return CART_PREFIX + email.trim().toLowerCase();
    }
}
