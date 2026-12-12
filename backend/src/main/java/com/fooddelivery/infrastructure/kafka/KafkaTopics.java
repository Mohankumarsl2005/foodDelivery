package com.fooddelivery.infrastructure.kafka;

/** Central list of Kafka topics used by the platform. */
public final class KafkaTopics {

    public static final String ORDER_CREATED = "order-created";
    public static final String PAYMENT_EVENTS = "payment-events";

    private KafkaTopics() {
    }
}
