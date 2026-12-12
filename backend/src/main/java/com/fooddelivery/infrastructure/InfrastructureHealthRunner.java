package com.fooddelivery.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Startup smoke test for Redis and Kafka connectivity.
 * Failures are logged as warnings so the application still boots
 * when optional infrastructure is temporarily unavailable.
 */
@Component
@ConditionalOnProperty(
        name = "infrastructure.health-check.enabled",
        havingValue = "true",
        matchIfMissing = true)
public class InfrastructureHealthRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InfrastructureHealthRunner.class);

    private final RedisConnectionFactory redisConnectionFactory;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public InfrastructureHealthRunner(
            RedisConnectionFactory redisConnectionFactory,
            KafkaTemplate<String, Object> kafkaTemplate) {
        this.redisConnectionFactory = redisConnectionFactory;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void run(String... args) {
        try {
            String redisResponse = redisConnectionFactory.getConnection().ping();
            log.info("Redis connection: {}", redisResponse);
        } catch (Exception ex) {
            log.warn("Redis is not reachable: {}", ex.getMessage());
        }

        try {
            kafkaTemplate.send("fooddelivery-health-check", "startup", "Spring Boot connected to Kafka!");
            log.info("Kafka connection: test message submitted");
        } catch (Exception ex) {
            log.warn("Kafka is not reachable: {}", ex.getMessage());
        }
    }
}
