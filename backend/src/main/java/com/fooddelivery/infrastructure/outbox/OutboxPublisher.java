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
import java.util.concurrent.TimeUnit;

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
        List<OutboxEvent> pending =
                outboxRepository.findTop50ByPublishedAtIsNullOrderByIdAsc();

        for (OutboxEvent event : pending) {
            try {
                if (!KafkaTopics.ORDER_CREATED.equals(event.getEventType())) {
                    // Do not silently discard an event type this publisher cannot handle.
                    log.error("Unsupported outbox event type '{}' for event {}",
                            event.getEventType(), event.getId());
                    break;
                }

                OrderCreatedEvent payload = objectMapper.readValue(
                        event.getPayload(), OrderCreatedEvent.class);

                // KafkaTemplate.send is asynchronous. Wait for the broker acknowledgement
                // before setting publishedAt, otherwise a failed send can lose the event.
                kafkaTemplate.send(
                        KafkaTopics.ORDER_CREATED,
                        event.getAggregateId(),
                        payload).get(10, TimeUnit.SECONDS);

                event.setPublishedAt(LocalDateTime.now());
                outboxRepository.save(event);
                log.debug("Published outbox event {}", event.getId());

            } catch (JacksonException ex) {
                // Keep the row pending for investigation; never mark a malformed event sent.
                log.error("Outbox event {} has an invalid payload; manual repair is required",
                        event.getId(), ex);
                break;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while publishing outbox event {}", event.getId(), ex);
                break;
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event {}; it will be retried",
                        event.getId(), ex);
                break;
            }
        }
    }
}
