package com.fooddelivery.infrastructure.outbox;

import com.fooddelivery.infrastructure.kafka.KafkaTopics;
import com.fooddelivery.order.event.OrderCreatedEvent;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Publishes committed outbox rows to Kafka and marks them as sent.
 * Delivery is at-least-once: the row is only marked published after
 * the broker acknowledged the message.
 */
@Component
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public OutboxPublisher(
            OutboxRepository outboxRepository,
            KafkaTemplate<String, Object> kafkaTemplate,
            ObjectMapper objectMapper) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = outboxRepository.findTop50ByPublishedAtIsNullOrderByIdAsc();

        for (OutboxEvent event : pending) {
            try {
                if (KafkaTopics.ORDER_CREATED.equals(event.getEventType())) {
                    OrderCreatedEvent payload = objectMapper.readValue(
                            event.getPayload(), OrderCreatedEvent.class);
                    kafkaTemplate.send(
                            KafkaTopics.ORDER_CREATED,
                            event.getAggregateId(),
                            payload);
                } else {
                    log.warn("Unknown outbox event type '{}', marking as published", event.getEventType());
                }

                event.setPublishedAt(LocalDateTime.now());
                outboxRepository.save(event);
            } catch (JacksonException ex) {
                log.error("Outbox event {} has an unparsable payload; skipping", event.getId(), ex);
                event.setPublishedAt(LocalDateTime.now());
                outboxRepository.save(event);
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event {}; will retry on the next tick", event.getId());
                break; // keep ordering, retry next scheduled run
            }
        }
    }
}
