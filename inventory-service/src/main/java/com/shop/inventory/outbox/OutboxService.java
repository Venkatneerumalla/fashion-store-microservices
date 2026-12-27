package com.shop.inventory.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outbox;
    private final ObjectMapper mapper;
    private final CurrentTrace trace;

    // Must run inside the transaction that changes the stock.
    @Transactional(propagation = Propagation.MANDATORY)
    public void record(String eventId, String aggregateId, String eventType, String topic, Object event) {
        try {
            outbox.save(new OutboxEvent(eventId, aggregateId, eventType, topic, mapper.writeValueAsString(event))
                    .withTrace(trace.traceId(), trace.spanId()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize " + eventType, e);
        }
    }
}