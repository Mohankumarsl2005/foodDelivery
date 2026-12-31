package com.fooddelivery.infrastructure.outbox;

import java.util.List;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

    // Lock selected rows until the publisher transaction finishes. This prevents
    // two application instances from publishing the same pending rows together.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select event from OutboxEvent event " +
            "where event.publishedAt is null order by event.id asc")
    List<OutboxEvent> findTop50ByPublishedAtIsNullOrderByIdAsc();
}
