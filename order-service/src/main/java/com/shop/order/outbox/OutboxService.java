package com.shop.order.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.order.domain.Order;
import com.shop.order.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class OutboxService {

    public static final String ORDER_CREATED_TOPIC = "order.created";

    private final OutboxEventRepository outbox;
    private final ObjectMapper mapper;
    private final CurrentTrace trace;

    // Must run inside the transaction that saves the order.
    @Transactional(propagation = Propagation.MANDATORY)
    public void recordOrderCreated(Order order) {
        String eventId = OutboxEvent.newId();
        OrderCreatedEvent event = new OrderCreatedEvent(
                eventId,
                order.getId(),
                order.getOrderTrackingNumber(),
                order.getCustomer().getEmail(),
                order.getTotalPrice(),
                order.getItems().stream()
                        .map(i -> new OrderCreatedEvent.Item(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
                        .toList(),
                Instant.now());
        try {
            outbox.save(new OutboxEvent(eventId, String.valueOf(order.getId()), "OrderCreated",
                    ORDER_CREATED_TOPIC, mapper.writeValueAsString(event)).withTrace(trace.traceId(), trace.spanId()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Could not serialize OrderCreated event", e);
        }
    }
}