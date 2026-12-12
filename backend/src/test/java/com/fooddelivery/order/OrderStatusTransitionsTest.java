package com.fooddelivery.order;

import com.fooddelivery.order.entity.OrderStatus;
import com.fooddelivery.order.entity.OrderStatusTransitions;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTransitionsTest {

    @Test
    void placedOrderCanBeConfirmedOrCancelled() {
        assertDoesNotThrow(() ->
                OrderStatusTransitions.validate(OrderStatus.PLACED, OrderStatus.CONFIRMED));
        assertDoesNotThrow(() ->
                OrderStatusTransitions.validate(OrderStatus.PLACED, OrderStatus.CANCELLED));
    }

    @Test
    void deliveredOrderIsTerminal() {
        assertThrows(IllegalStateException.class,
                () -> OrderStatusTransitions.validate(OrderStatus.DELIVERED, OrderStatus.PLACED));
        assertThrows(IllegalStateException.class,
                () -> OrderStatusTransitions.validate(OrderStatus.DELIVERED, OrderStatus.CANCELLED));
    }

    @Test
    void skippedPhasesAreRejected() {
        assertThrows(IllegalStateException.class,
                () -> OrderStatusTransitions.validate(OrderStatus.PLACED, OrderStatus.OUT_FOR_DELIVERY));
        assertThrows(IllegalStateException.class,
                () -> OrderStatusTransitions.validate(OrderStatus.PREPARING, OrderStatus.DELIVERED));
    }

    @Test
    void nullStatusesAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> OrderStatusTransitions.validate(null, OrderStatus.CONFIRMED));
        assertThrows(IllegalArgumentException.class,
                () -> OrderStatusTransitions.validate(OrderStatus.PLACED, null));
    }
}
