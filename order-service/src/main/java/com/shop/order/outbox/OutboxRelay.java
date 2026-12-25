package com.shop.order.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {

    private final OutboxEventRepository outbox;
    private final KafkaTemplate<String, String> kafka;

    @Value("${app.outbox.batch-size:50}")
    private int batchSize;

    // Single instance only. With several instances this query would need "FOR UPDATE SKIP LOCKED".
    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        List<OutboxEvent> pending = outbox.findByPublishedAtIsNullOrderByCreatedAtAscIdAsc(PageRequest.of(0, batchSize));
        for (OutboxEvent event : pending) {
            try {
                // The key is the order id: all events of one order go to the same partition, in order.
                kafka.send(event.getTopic(), event.getAggregateId(), event.getPayload()).get(10, TimeUnit.SECONDS);
                outbox.markPublished(event.getId(), Instant.now());
                log.info("Published {} for order {} to {}", event.getEventType(), event.getAggregateId(), event.getTopic());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                // Stop here and try again on the next poll, so events are never sent out of order.
                log.warn("Could not publish event {} (will retry): {}", event.getId(), e.toString());
                return;
            }
        }
    }
}