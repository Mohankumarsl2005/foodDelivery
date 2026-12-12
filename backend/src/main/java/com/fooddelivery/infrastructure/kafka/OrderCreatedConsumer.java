package com.fooddelivery.infrastructure.kafka;

import com.fooddelivery.notification.service.NotificationService;
import com.fooddelivery.order.event.OrderCreatedEvent;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Consumes order-created events and persists a notification
 * for the customer who placed the order.
 */
@Component
public class OrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);

    private final NotificationService notificationService;

    public OrderCreatedConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(
            topics = KafkaTopics.ORDER_CREATED,
            groupId = "fooddelivery-notification",
            containerFactory = "orderCreatedListenerFactory")
    public void onOrderCreated(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent for order {}", event.orderId());

        String message = "Your order #" + event.orderId() + " for " + event.totalAmount()
                + " has been placed with " + event.items().size() + " item(s).";

        notificationService.createNotification(event.customerId(), message);
    }
}
